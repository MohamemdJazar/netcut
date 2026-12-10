'use strict';
const { contextBridge, ipcRenderer } = require('electron');
const call = (ch) => (...a) => ipcRenderer.invoke(ch, ...a);
contextBridge.exposeInMainWorld('qat', {
  init: call('init'),
  setRules: call('set-rules'),
  addProgram: call('add-program'),
  saveSchedule: call('save-schedule'),
  deleteSchedule: call('delete-schedule'),
  clearAll: call('clear-all'),
  relaunchAdmin: call('relaunch-admin'),
  usage: call('usage'),
  uninstall: call('uninstall'),
});
