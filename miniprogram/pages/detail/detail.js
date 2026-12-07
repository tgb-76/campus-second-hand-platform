const { request } = require('../../utils/request');
const app = getApp();

const COND = { 0: '全新', 1: '九成新', 2: '八成新', 3: '七成新及以下' };

Page({
  data: { item: {}, imgs: [], favored: false, condText: '' },
  onLoad(opt) { this.id = opt.id; },
  onShow() { this.load(); },
  load() {
    request('/api/item/' + this.id).then(d => {
      d.condText = COND[d.cond];
      this.setData({
        item: d,
        imgs: d.images ? d.images.split(',').map(s => s.startsWith('http') ? s : app.globalData.BASE_URL + s) : [],
        condText: d.condText
      });
      if (app.globalData.token) this.checkFav();
    });
  },
  checkFav() {
    request('/api/favorite/my').then(rows => {
      this.setData({ favored: rows.some(f => f.id === Number(this.id)) });
    });
  },
  fav() {
    if (!app.globalData.token) return wx.navigateTo({ url: '/pages/login/login' });
    request('/api/favorite/toggle?itemId=' + this.id, 'POST').then(() => {
      this.setData({ favored: !this.data.favored });
      wx.showToast({ title: this.data.favored ? '已收藏' : '已取消', icon: 'none' });
    });
  },
  chat() {
    if (!app.globalData.token) return wx.navigateTo({ url: '/pages/login/login' });
    // chat 是 tabBar 页面，switchTab 无法带参，经全局变量传递目标会话
    app.globalData.pendingChat = { to: this.data.item.sellerId, toName: '卖家' };
    wx.switchTab({ url: '/pages/chat/chat' });
  },
  buy() {
    if (!app.globalData.token) return wx.navigateTo({ url: '/pages/login/login' });
    request('/api/order/place?itemId=' + this.id, 'POST').then(() => {
      wx.showToast({ title: '下单成功', icon: 'success' });
      setTimeout(() => wx.navigateTo({ url: '/pages/order/order' }), 600);
    });
  }
});
