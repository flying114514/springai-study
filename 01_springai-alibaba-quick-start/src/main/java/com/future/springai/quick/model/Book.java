package com.future.springai.quick.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 书
 */
@Data
public class Book implements Serializable {
    // 书名
    private String name;
    // 作者
    private String author;
}
