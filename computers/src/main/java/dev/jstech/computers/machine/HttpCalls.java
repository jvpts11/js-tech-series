/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.Numbers;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;

/**
 * The call of HTTP that asks the network to carry something: a handler answering the request it was handed, through
 * its machine's {@link HttpService} (computers/docs/design/internet.md). A request is answered once; answering it again
 * stops the program, as a web framework refuses a second answer.
 */
@TextHolder
final class HttpCalls {

    private static final String REQUEST = "HttpRequest";
    private static final String ANSWERED = "Answered";
    private static final int LOWEST_STATUS = 100;
    private static final int HIGHEST_STATUS = 599;
    private static final TextKey TWICE = TextKey.of("jsc.service.http.twice", "this request was answered already");
    private static final TextKey GONE = TextKey.of("jsc.service.http.gone",
            "the client that sent this request is gone, or it was answered already");
    private static final TextKey BAD_STATUS = TextKey.of("jsc.service.http.bad_status",
            "%s is no HTTP status: 100 to 599");

    private HttpCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        MachineCalls.bind(bindings, MachineServices::http, REQUEST, "Respond",
                (http, call, target, arguments, line) -> {
                    final Values.Obj request = (Values.Obj) target;
                    final int status = Numbers.toInt(arguments[0]);
                    if (status < LOWEST_STATUS || status > HIGHEST_STATUS) {
                        throw new Halt(Halt.Reason.OUT_OF_RANGE, line, BAD_STATUS.with(status));
                    }
                    if (Boolean.TRUE.equals(request.get(ANSWERED))) {
                        throw new Halt(Halt.Reason.USE_AFTER_DISPOSE, line, TWICE.text());
                    }
                    request.set(ANSWERED, true);
                    final List<String> headers = request.get("ReplyHeaders") instanceof Values.ListValue list
                            ? list.items().stream().map(String::valueOf).toList() : List.of();
                    final long id = request.get("Id") instanceof Number number ? number.longValue() : 0L;
                    if (!http.respond(id, call.callerId(), status, headers, String.valueOf(arguments[1]))) {
                        throw new Halt(Halt.Reason.USE_AFTER_DISPOSE, line, GONE.text());
                    }
                    return null;
                }, "int", "string");
    }
}
