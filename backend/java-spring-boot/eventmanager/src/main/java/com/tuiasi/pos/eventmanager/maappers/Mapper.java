package com.tuiasi.pos.eventmanager.maappers;

public interface Mapper<A, B> {
    B mapTo(A a);
    A mapFrom(B b);
}
