const { request } = require('../../utils/request');
const app = getApp();

Page({
  data: { username: '', password: '', isReg: false, nickname: '' },
  onInput(e) { this.setData({ [e.currentTarget.dataset.k]: e.detail.value }); },
  toggleReg() { this.setData({ isReg: !this.data.isReg }); },
  doLogin() {
    const { username, password, isReg } = this.data;
    if (!username || !password) return wx.showToast({ title: '请填写完整', icon: 'none' });
    const path = isReg ? '/api/user/register' : '/api/user/login';
    const body = isReg
      ? { studentNo: username, password, nickname: username }
      : { studentNo: username, password };
    request(path, 'POST', body).then(d => {
      app.globalData.token = d.token;
      app.globalData.userInfo = { id: d.userId, nickname: d.nickname, studentNo: username, role: d.role };
      wx.setStorageSync('token', d.token);
      wx.setStorageSync('userInfo', app.globalData.userInfo);
      wx.showToast({ title: isReg ? '注册成功' : '登录成功', icon: 'success' });
      setTimeout(() => wx.switchTab({ url: '/pages/index/index' }), 600);
    }).catch(() => {});
  }
});
