const { request } = require('../../utils/request');

const ST = { 0: '待确认', 1: '进行中', 2: '已完成', 3: '已取消' };

Page({
  data: { orders: [], tab: 'buy' },
  onShow() { this.load(); },
  load() {
    request('/api/order/my').then(rows => {
      const myId = (wx.getStorageSync('userInfo') || {}).id;
      rows.forEach(o => { o.stText = ST[o.status]; });
      const tab = this.data.tab;
      this.setData({ orders: rows.filter(o => tab === 'buy' ? o.buyerId === myId : o.sellerId === myId) });
    });
  },
  switchTab(e) { this.setData({ tab: e.currentTarget.dataset.t }); this.load(); },
  confirm(e) { request('/api/order/' + e.currentTarget.dataset.id + '/confirm', 'POST').then(() => this.load()); },
  finish(e) { request('/api/order/' + e.currentTarget.dataset.id + '/finish', 'POST').then(() => this.load()); },
  cancel(e) { request('/api/order/' + e.currentTarget.dataset.id + '/cancel', 'POST').then(() => this.load()); }
});
