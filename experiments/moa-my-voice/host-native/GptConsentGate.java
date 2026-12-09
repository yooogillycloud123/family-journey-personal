package com.juhyeon.familyjournea.myvoice;
/** Pure authorization check; absence of a captured enrollment revision fails closed. */
final class GptConsentGate {
 static boolean permits(boolean enabled,long activeEpoch,long capturedEpoch,String activeProfile,String capturedProfile){
  return enabled&&activeEpoch>0&&activeEpoch==capturedEpoch&&activeProfile!=null&&!activeProfile.isEmpty()&&activeProfile.equals(capturedProfile);
 }
}
