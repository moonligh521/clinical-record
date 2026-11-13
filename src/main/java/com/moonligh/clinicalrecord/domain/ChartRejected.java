package com.moonligh.clinicalrecord.domain;

/** 请求不合法。不是档案为空，也不是服务故障。 */
public class ChartRejected extends RuntimeException {

    public ChartRejected(String message) {
        super(message);
    }
}
