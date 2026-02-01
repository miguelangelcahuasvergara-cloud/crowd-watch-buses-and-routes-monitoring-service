package com.crowdwatch.barm.interfaces.resources;

import java.util.List;
import java.util.function.Function;

import jakarta.ws.rs.core.Response.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import static java.util.Objects.isNull;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@JsonInclude(Include.NON_EMPTY)
public class Result<T> {
    private T data;
    private String message;
    private List<String> errors;
    @Builder.Default
    private Status httpStatus = Status.OK;

    public <R> Result<R> map(Function<T, R> mapper) {
        R newData = null;
        if(!isNull(data)) {
            newData = mapper.apply(data);
        }
        return new Result<R>(newData, message, errors, httpStatus);
    }
}
