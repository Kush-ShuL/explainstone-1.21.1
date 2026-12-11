package com.ginka.explainstone.neoforge;

import com.ginka.explainstone.Explainstone;
import com.ginka.explainstone.client.ClientSetup;

/** 客户端初始化单独成类：专用服务器上这个类不会被加载。 */
final class ExplainstoneNeoForgeClient {

    private ExplainstoneNeoForgeClient() {
    }

    static void init() {
        ClientSetup.init(Explainstone.configDir);
    }
}
