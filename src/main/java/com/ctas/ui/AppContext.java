package com.ctas.ui;

import com.ctas.service.CtasService;

import java.util.ArrayList;
import java.util.List;

/** Holds the service and lets tabs tell each other "data changed, reload". */
public final class AppContext {

    private static CtasService service;
    private static final List<Runnable> listeners = new ArrayList<>();

    private AppContext() { }

    public static void init(CtasService s) { service = s; }

    public static CtasService service() { return service; }

    public static void onChange(Runnable listener) { listeners.add(listener); }

    public static void fireChange() { listeners.forEach(Runnable::run); }
}
