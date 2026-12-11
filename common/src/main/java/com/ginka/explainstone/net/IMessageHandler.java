package com.ginka.explainstone.net;

/** 消息处理器。返回值恒为 null（回话一律另发一条消息）。 */
public interface IMessageHandler<T extends IMessage, R> {

    R onMessage(T message, MessageContext context);
}
