package com.actiontech.db2plugin.interceptor;

import io.grpc.*;

/**
 * CE版拦截器，社区版上不能使用该插件
 *
 * @author zhsy
 * @Date 2023-04-25
 */
public class EnterpriseCheckGrpcInterceptor implements ServerInterceptor {
    private String projectKey = "project";
    private String ProjectValue = "action-sqle-ee-asdf";

    public EnterpriseCheckGrpcInterceptor() {
    }

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
        String v = headers.get(Metadata.Key.of(projectKey, Metadata.ASCII_STRING_MARSHALLER));
        if (v != null && v.equals(ProjectValue)) {
            return next.startCall(call, headers);
        }
        call.close(Status.CANCELLED.withDescription("the Enterprise Edition plugin only supports running on the Enterprise Edition SQLE"), headers);
        return new ServerCall.Listener<ReqT>() {
        };
    }
}
