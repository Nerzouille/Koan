/*
 * Tells Koan how tall the page is (in screen pixels), so its dock only slides away on pages that
 * still scroll once it has (a short page keeps it still). Only the page's height is sent, nothing
 * else is read. Sent on load and whenever the page's size changes (at most every 250 ms).
 */
"use strict";

function height() {
  const root = document.documentElement;
  const css = Math.max(root ? root.scrollHeight : 0, document.body ? document.body.scrollHeight : 0);
  const zoom = window.visualViewport ? window.visualViewport.scale : 1;
  return Math.round(css * window.devicePixelRatio * zoom);
}

let port = null;
let last = -1;
let timer = null;

function report() {
  timer = null;
  if (!port) return;
  const h = height();
  if (h === last) return;
  last = h;
  port.postMessage({ height: h });
}

function soon() {
  if (timer === null) timer = setTimeout(report, 250);
}

function connect() {
  port = browser.runtime.connectNative("koanPageHeight");
  last = -1;
  report();
}

connect();
window.addEventListener("resize", soon);
if (window.visualViewport) window.visualViewport.addEventListener("resize", soon);
if (window.ResizeObserver && document.documentElement) new ResizeObserver(soon).observe(document.documentElement);
// A page restored from the back/forward cache doesn't run this again: reconnect.
window.addEventListener("pageshow", () => { if (!port) connect(); });
window.addEventListener("pagehide", () => { if (port) port.disconnect(); port = null; });
