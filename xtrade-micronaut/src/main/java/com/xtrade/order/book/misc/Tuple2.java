package com.xtrade.order.book.misc;

import java.util.Comparator;
import java.util.Objects;
import java.util.function.Function;

class Tuple2Impl<T, U> implements Tuple2<T, U> {
    private final T _1;
    private final U _2;

    public Tuple2Impl(T _1, U _2) {
        this._1 = _1;
        this._2 = _2;
    }

    @Override
    public T get_1() {
        return _1;
    }

    @Override
    public U get_2() {
        return _2;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tuple2Impl<?, ?> tuple2 = (Tuple2Impl<?, ?>) o;
        return Objects.equals(_1, tuple2._1) && Objects.equals(_2, tuple2._2);
    }

    @Override
    public int hashCode() {
        return Objects.hash(_1, _2);
    }
}

public interface Tuple2<T, U> {
    T get_1();
    U get_2();

    static <T,U> Tuple2<T, U> newInstance(T x, U y) {
        return new Tuple2Impl<>(x, y);
    }

    static <X extends Comparable<X>, Y extends Comparable<Y>> Comparator<Tuple2<X, Y>> getComparator(Class<X> cls1, Class<Y> cls2) {
        return Comparator
            .comparing((Function<Tuple2<X, Y>, X>) Tuple2::get_1)
            .thenComparing(Tuple2::get_2);
    }

    static <X extends Comparable<X>, Y extends Comparable<Y>> Comparator<Tuple2<X, Y>> getComparator(Tuple2<X, Y> tuple) {
        return Comparator
            .comparing((Function<Tuple2<X, Y>, X>) Tuple2::get_1)
            .thenComparing(Tuple2::get_2);
    }
}
