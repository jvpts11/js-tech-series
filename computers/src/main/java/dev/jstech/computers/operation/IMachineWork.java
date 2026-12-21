/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

/**
 * An Operation whose work the machines of the network do, not the Mainframe: a TRAIN, an INFER, a LOAD run on the
 * accelerators of the AI Servers and computers they go to (computers/docs/design/ai.md). The Mainframe dispatches and
 * logs it, and it holds none of the Mainframe's queues.
 */
public interface IMachineWork extends INetworkOperation {
}
