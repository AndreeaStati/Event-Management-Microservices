package com.tuiasi.pos.clientservice.mappers;

public interface Mapper<A, B> {
    B mapTo(A a);
    A mapFrom(B b);
}