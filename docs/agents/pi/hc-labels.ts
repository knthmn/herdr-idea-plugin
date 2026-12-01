/**
 * hc-labels: writes the session name as the `title` label on the herdr-core terminal that runs
 * this pi. Other hc clients (for example the Herdr IntelliJ plugin) read it.
 * Outside an hc terminal (no HC_TERMINAL_ID) it does nothing.
 */

import { execFile } from "node:child_process";
import { accessSync, constants } from "node:fs";
import { homedir } from "node:os";
import { delimiter, join } from "node:path";

import type { ExtensionAPI } from "@earendil-works/pi-coding-agent";

function findHc(): string | undefined {
  const dirs = (process.env.PATH ?? "").split(delimiter).filter(Boolean);
  for (const path of [...dirs.map((d) => join(d, "hc")), join(homedir(), ".local/bin/hc")]) {
    try {
      accessSync(path, constants.X_OK);
      return path;
    } catch {}
  }
  return undefined;
}

export default function (pi: ExtensionAPI) {
  const terminal = process.env.HC_TERMINAL_ID;
  if (!terminal) return;
  const hc = findHc();
  if (!hc) return;

  let written: string | undefined;

  const write = () => {
    const title = pi.getSessionName() ?? "";
    if (title === written) return;
    written = title;
    execFile(hc, ["label", terminal, `title=${title}`], () => {});
  };

  pi.on("session_start", async () => write());
  pi.on("session_info_changed", async () => write());
}
