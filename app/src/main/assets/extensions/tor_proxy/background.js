(() => {
  const NATIVE_APP = "hardcorezTorProxy";
  const FILTER_URLS = { urls: ["http://*/*", "https://*/*", "ws://*/*", "wss://*/*"] };

  let port = null;
  let reconnectTimer = null;
  let state = {
    mode: "direct",
    host: "127.0.0.1",
    port: 0,
  };

  function isValidPort(p) {
    return typeof p === "number" && Number.isInteger(p) && p >= 1 && p <= 65535;
  }

  function scheduleReconnect() {
    if (reconnectTimer !== null) return;
    reconnectTimer = setTimeout(() => {
      reconnectTimer = null;
      connectNative();
    }, 500);
  }

  function connectNative() {
    try {
      port = browser.runtime.connectNative(NATIVE_APP);
    } catch (_err) {
      if (state.mode !== "direct") {
        state.mode = "block";
      }
      scheduleReconnect();
      return;
    }

    port.onMessage.addListener((msg) => {
      if (msg && typeof msg.mode === "string") {
        const nextMode =
          msg.mode === "socks" || msg.mode === "block" || msg.mode === "direct"
            ? msg.mode
            : "block";
        const nextHost =
          typeof msg.host === "string" && msg.host.length > 0 ? msg.host : "127.0.0.1";
        const nextPort = typeof msg.port === "number" ? msg.port : 0;

        state = {
          mode: nextMode,
          host: nextHost,
          port: isValidPort(nextPort) ? nextPort : 0,
        };

        try {
          port.postMessage({ ok: true, mode: state.mode, port: state.port });
        } catch (_err) {
          // Ignore ack failure if disconnecting.
        }
      }
    });

    port.onDisconnect.addListener(() => {
      port = null;
      if (state.mode !== "direct") {
        state.mode = "block";
      }
      scheduleReconnect();
    });
  }

  browser.webRequest.onBeforeRequest.addListener(
    () => {
      if (state.mode === "block") {
        return { cancel: true };
      }
      if (state.mode === "socks" && !isValidPort(state.port)) {
        return { cancel: true };
      }
      return {};
    },
    FILTER_URLS,
    ["blocking"]
  );

  browser.proxy.onRequest.addListener(() => {
    if (state.mode === "socks" && isValidPort(state.port)) {
      return [
        {
          type: "socks",
          host: state.host,
          port: state.port,
          proxyDNS: true,
        },
        null,
      ];
    }
    if (state.mode === "block") {
      return [
        {
          type: "socks",
          host: "127.0.0.1",
          port: 1,
          proxyDNS: true,
        },
        null,
      ];
    }
    return { type: "direct" };
  }, FILTER_URLS);

  connectNative();
})();
