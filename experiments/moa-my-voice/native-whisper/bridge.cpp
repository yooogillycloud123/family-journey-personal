#include <jni.h>
#include <whisper.h>
#include <string>
#include <vector>
#include <memory>
#include <cstdio>
static std::string escape(const char* s){
    std::string out;
    for(const unsigned char* p=(const unsigned char*)s;*p;++p){
        if(*p=='"'||*p=='\\'){out+='\\';out+=(char)*p;}
        else if(*p<32){char b[7];std::snprintf(b,sizeof(b),"\\u%04x",(unsigned)*p);out+=b;}
        else out+=(char)*p;
    }
    return out;
}
extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_juhyeon_familyjournea_myvoice_MoaWhisperNative_infer(JNIEnv* env,jclass,jstring model,jshortArray pcm,jint threads){
    if(!model||!pcm||threads<1||threads>4)return nullptr;
    const int n=env->GetArrayLength(pcm);
    if(n<=0||n>16000*300)return nullptr;
    const char* path=env->GetStringUTFChars(model,nullptr);if(!path)return nullptr;
    auto cp=whisper_context_default_params();cp.use_gpu=false;
    auto* raw=whisper_init_from_file_with_params(path,cp);
    env->ReleaseStringUTFChars(model,path);
    if(!raw)return nullptr;
    std::unique_ptr<whisper_context,decltype(&whisper_free)> ctx(raw,whisper_free);
    if(!whisper_is_multilingual(ctx.get()))return nullptr;
    std::vector<jshort> source(n);env->GetShortArrayRegion(pcm,0,n,source.data());if(env->ExceptionCheck())return nullptr;
    std::vector<float> samples(n);bool nonzero=false;
    for(int i=0;i<n;i++){samples[i]=source[i]/32768.0f;if(source[i])nonzero=true;}
    std::string out="[";
    if(nonzero){
        auto p=whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
        p.language="ko";p.translate=false;p.n_threads=threads;p.print_progress=false;p.print_realtime=false;p.print_timestamps=false;p.print_special=false;
        if(whisper_full(ctx.get(),p,samples.data(),n)!=0)return nullptr;
        for(int i=0;i<whisper_full_n_segments(ctx.get());i++){
            if(i)out+=",";
            const char* s=whisper_full_get_segment_text(ctx.get(),i);if(!s)return nullptr;
            out+="{\"startMs\":"+std::to_string(whisper_full_get_segment_t0(ctx.get(),i)*10)+",\"endMs\":"+std::to_string(whisper_full_get_segment_t1(ctx.get(),i)*10)+",\"speaker\":\"unknown\",\"verified\":false,\"text\":\""+escape(s)+"\"}";
            if(out.size()>500000)return nullptr;
        }
    }
    out+="]";
    auto result=env->NewByteArray((jsize)out.size());if(result)env->SetByteArrayRegion(result,0,(jsize)out.size(),reinterpret_cast<const jbyte*>(out.data()));return result;
}
