package com.juhyeon.familyjourney
import org.json.JSONObject
/** Never infer a reset time from a plan-limit error. No paid fallback. */
object MyVoicePlanErrors {
    fun classify(http:Int,o:JSONObject?):String{
        val error=o?.optJSONObject("error")?:o?.optJSONObject("response")?.optJSONObject("error")
        val code=error?.optString("code")?.takeIf{it.isNotBlank()}?:o?.optString("code").orEmpty()
        return when(code){
            "subscription_sharing_usage_limit_exceeded" -> "PLAN_LIMIT"
            "subscription_sharing_usage_unavailable","subscription_sharing_user_unavailable" -> "PLAN_TEMPORARY"
            "subscription_sharing_user_not_eligible" -> "PLAN_NOT_ELIGIBLE"
            "subscription_sharing_unsupported_capability","subscription_sharing_route_not_supported" -> "PLAN_UNSUPPORTED"
            "subscription_sharing_invalid_user","chatpass_v2_scope_not_authorized","chatpass_v2_invalid_authorization_context" -> "PLAN_AUTH_INVALID"
            else -> when(http){429->"PLAN_LIMIT";503->"HTTP_503";0->"PROVIDER_RESPONSE_UNKNOWN";else->"HTTP_"+http}
        }
    }
}
