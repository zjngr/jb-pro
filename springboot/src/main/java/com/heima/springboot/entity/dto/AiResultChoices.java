package com.heima.springboot.entity.dto;

public class AiResultChoices {
    private AiResultDelta delta;
    private AiResultMessage message;
    private Integer index;

    public AiResultDelta getDelta() {
        return delta;
    }

    public void setDelta(AiResultDelta delta) {
        this.delta = delta;
    }

    public Integer getIndex() {
        return index;
    }

    public void setIndex(Integer index) {
        this.index = index;
    }

    public AiResultMessage getMessage() {
        return message;
    }

    public void setMessage(AiResultMessage message) {
        this.message = message;
    }
}
