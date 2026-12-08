#include <jni.h>
#include "llama.h"
#include <atomic>
#include <chrono>
#include <mutex>
#include <memory>
#include <stdexcept>
#include <string>
#include <vector>
static std::mutex gate;
static std::atomic<bool> cancelled{false};
using Clock=std::chrono::steady_clock;
static bool abort_cb(void *p){return cancelled.load()||Clock::now()>=*static_cast<Clock::time_point*>(p);}
static void silent(enum ggml_log_level,const char*,void*){}
static std::string read(JNIEnv *e,jbyteArray a){
 if(!a)throw std::runtime_error("INPUT");
 auto n=e->GetArrayLength(a);if(n<=0||n>16000)throw std::runtime_error("INPUT_LIMIT");
 std::string s(n,'\0');e->GetByteArrayRegion(a,0,n,reinterpret_cast<jbyte*>(s.data()));return s;
}
extern "C" JNIEXPORT void JNICALL Java_com_juhyeon_familyjournea_myvoice_HostOfflineEnglish_cancelNative(JNIEnv*,jclass){cancelled.store(true);}
extern "C" JNIEXPORT jbyteArray JNICALL Java_com_juhyeon_familyjournea_myvoice_HostOfflineEnglish_generateNative(JNIEnv *e,jclass,jbyteArray path,jbyteArray input){
 std::lock_guard<std::mutex> guard(gate);cancelled.store(false);
 try{
  static std::once_flag once;std::call_once(once,[]{llama_log_set(silent,nullptr);llama_backend_init();});
  auto modelPath=read(e,path),prompt=read(e,input);
  auto until=Clock::now()+std::chrono::seconds(150);
  auto mp=llama_model_default_params();mp.n_gpu_layers=0;mp.use_mmap=true;
  std::unique_ptr<llama_model,decltype(&llama_model_free)> model(llama_model_load_from_file(modelPath.c_str(),mp),llama_model_free);
  if(!model||abort_cb(&until))throw std::runtime_error("LOCAL_MODEL_LOAD");
  auto vocab=llama_model_get_vocab(model.get());
  int n=-llama_tokenize(vocab,prompt.data(),prompt.size(),nullptr,0,true,true);
  if(n<=0||n>1024)throw std::runtime_error("LOCAL_PROMPT_LIMIT");
  std::vector<llama_token> tokens(n);
  if(llama_tokenize(vocab,prompt.data(),prompt.size(),tokens.data(),n,true,true)!=n)throw std::runtime_error("LOCAL_TOKENIZE");
  auto cp=llama_context_default_params();cp.n_ctx=2048;cp.n_batch=1024;cp.n_ubatch=256;cp.n_threads=3;cp.n_threads_batch=3;cp.abort_callback=abort_cb;cp.abort_callback_data=&until;
  std::unique_ptr<llama_context,decltype(&llama_free)> ctx(llama_init_from_model(model.get(),cp),llama_free);
  if(!ctx)throw std::runtime_error("LOCAL_CONTEXT");
  std::unique_ptr<llama_sampler,decltype(&llama_sampler_free)> sampler(llama_sampler_chain_init(llama_sampler_chain_default_params()),llama_sampler_free);
  if(!sampler)throw std::runtime_error("LOCAL_SAMPLER");
  llama_sampler_chain_add(sampler.get(),llama_sampler_init_greedy());
  auto batch=llama_batch_get_one(tokens.data(),n);std::string out;bool ended=false;
  for(int i=0;i<768;i++){
   if(abort_cb(&until)||llama_decode(ctx.get(),batch)!=0)throw std::runtime_error("LOCAL_INTERRUPTED");
   auto t=llama_sampler_sample(sampler.get(),ctx.get(),-1);
   if(llama_vocab_is_eog(vocab,t)){ended=true;break;}
   char buf[512];int len=llama_token_to_piece(vocab,t,buf,sizeof(buf),0,false);
   if(len<0||len>512)throw std::runtime_error("LOCAL_TOKEN");
   out.append(buf,len);if(out.size()>24000)throw std::runtime_error("LOCAL_OUTPUT_LIMIT");
   tokens[0]=t;batch=llama_batch_get_one(tokens.data(),1);
  }
  if(!ended||out.empty()||abort_cb(&until))throw std::runtime_error("LOCAL_INCOMPLETE");
  auto a=e->NewByteArray(out.size());if(a)e->SetByteArrayRegion(a,0,out.size(),reinterpret_cast<const jbyte*>(out.data()));return a;
 }catch(const std::exception&x){auto cls=e->FindClass("java/io/IOException");if(cls)e->ThrowNew(cls,x.what());return nullptr;}
}
