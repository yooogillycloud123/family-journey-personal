package com.juhyeon.familyjournea.ai;
public class TestProvider851{
 public static void main(String[] args){
  long t=1900000000000L;
  if(!MoaProviderPolicy851.same("  PUT  away ","put away"))throw new AssertionError("same expression");
  if(!MoaProviderPolicy851.same("I’ve been","I've been"))throw new AssertionError("apostrophe");
  if(MoaProviderPolicy851.same("put away","put on"))throw new AssertionError("different");
  if(!MoaProviderPolicy851.preferred(t,0).equals("youglish"))throw new AssertionError("default");
  if(!MoaProviderPolicy851.preferred(t,t).equals("caption"))throw new AssertionError("quota");
  if(!MoaProviderPolicy851.held(t+86399999L,t))throw new AssertionError("early retry");
  if(MoaProviderPolicy851.held(t+86400000L,t))throw new AssertionError("end");
  if(!MoaProviderPolicy851.held(t-1000,t))throw new AssertionError("clock rollback");
  System.out.println("R851_PROVIDER_QUOTA_HOLD_AND_QUERY_POLICY_PASS");
 }
}
