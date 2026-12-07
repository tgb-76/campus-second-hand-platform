const app = getApp();

Page({
  data: { user: null },
  onShow() {
    this.setData({ user: app.globalData.userInfo });
  },
  go(e) {
    const url = e.currentTarget.dataset.url;
    if (!app.globalData.token) return wx.navigateTo({ url: '/pages/login/login' });
    url === '/pages/publish/publish' ? wx.switchTab({ url }) : wx.navigateTo({ url });
  },
  myItems() {
    if (!app.globalData.token) return wx.navigateTo({ url: '/pages/login/login' });
    wx.showModal({
      title: '我发布的物品',
      content: '在首页搜索你的昵称即可查看；审核未通过的物品可在发布页重新提交。',
      showCancel: false
    });
  },
  logout() {
    wx.removeStorageSync('token');
    wx.removeStorageSync('userInfo');
    app.globalData.token = '';
    app.globalData.userInfo = null;
    this.setData({ user: null });
    wx.showToast({ title: '已退出', icon: 'none' });
  }
});
