// 全局配置：BASE_URL 改成你电脑的局域网 IP（手机真机调试时不能用 localhost）
App({
  globalData: {
    // 本机模拟器可用 http://localhost:8080
    BASE_URL: 'http://localhost:8080',
    token: '',
    userInfo: null
  },
  onLaunch() {
    const t = wx.getStorageSync('token');
    if (t) this.globalData.token = t;
    const u = wx.getStorageSync('userInfo');
    if (u) this.globalData.userInfo = u;
  }
});
