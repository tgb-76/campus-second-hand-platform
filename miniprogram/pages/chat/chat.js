const { request } = require('../../utils/request');
const app = getApp();

Page({
  data: {
    contacts: [], msgs: [], to: 0, toName: '', txt: '',
    myId: (wx.getStorageSync('userInfo') || {}).id
  },
  onShow() {
    // 从物品详情点"联系卖家"：switchTab 无法带参，经全局变量传入
    const pending = app.globalData.pendingChat;
    if (pending) {
      app.globalData.pendingChat = null;
      this.open(pending.to, pending.toName);
    } else if (!this.data.to) {
      this.loadContacts();
    }
  },
  open(to, toName) {
    to = Number(to);
    this.setData({ to, toName: toName || ('用户' + to) });
    wx.setNavigationBarTitle({ title: this.data.toName });
    this.connectWs(to);
    this.loadMsgs(to);
  },
  back() {
    if (this.ws) { this.ws.close(); this.ws = null; }
    this.setData({ to: 0, msgs: [] });
    wx.setNavigationBarTitle({ title: '私信' });
    this.loadContacts();
  },
  onUnload() { if (this.ws) this.ws.close(); },
  loadContacts() {
    request('/api/message/contacts').then(ids => {
      this.setData({ contacts: (ids || []).map(id => ({ other: id })) });
    });
  },
  loadMsgs(to) {
    request('/api/message/conversation?otherId=' + to).then(msgs => this.setData({ msgs }));
  },
  connectWs(to) {
    const base = app.globalData.BASE_URL.replace('http', 'ws');
    this.ws = wx.connectSocket({ url: base + '/ws/chat/' + this.data.myId });
    this.ws.onMessage(r => {
      const m = JSON.parse(r.data);
      if (m.type === 'chat' && m.from === to) {
        this.setData({ msgs: this.data.msgs.concat({ fromId: m.from, toId: this.data.myId, content: m.content }) });
      } else if (m.type === 'offline') {
        wx.showToast({ title: m.msg, icon: 'none' });
      }
    });
  },
  onInput(e) { this.setData({ txt: e.detail.value }); },
  send() {
    const txt = this.data.txt.trim();
    if (!txt) return;
    if (!this.ws) this.connectWs(this.data.to);
    this.ws.send({ data: JSON.stringify({ to: this.data.to, content: txt }) });
    this.setData({
      msgs: this.data.msgs.concat({ fromId: this.data.myId, toId: this.data.to, content: txt }),
      txt: ''
    });
  },
  openChat(e) {
    const o = e.currentTarget.dataset.o;
    this.open(o.other, '用户' + o.other);
  }
});
