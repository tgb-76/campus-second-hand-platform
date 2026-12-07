// 统一请求封装：自动带 token，401 跳登录
const app = getApp();

const request = (url, method = 'GET', data = null) =>
  new Promise((resolve, reject) => {
    wx.request({
      url: app.globalData.BASE_URL + url,
      method,
      data,
      header: { Authorization: 'Bearer ' + app.globalData.token },
      success(res) {
        if (res.statusCode === 401) {
          wx.removeStorageSync('token');
          app.globalData.token = '';
          wx.navigateTo({ url: '/pages/login/login' });
          return reject(new Error('未登录'));
        }
        if (res.data && (res.data.code === 200 || res.data.code === 0)) {
          resolve(res.data.data);
        } else {
          wx.showToast({ title: (res.data && res.data.msg) || '请求失败', icon: 'none' });
          reject(res.data);
        }
      },
      fail: reject
    });
  });

const upload = filePath =>
  new Promise((resolve, reject) => {
    wx.uploadFile({
      url: app.globalData.BASE_URL + '/api/file/upload',
      filePath,
      name: 'file',
      header: { Authorization: 'Bearer ' + app.globalData.token },
      success(res) {
        const d = JSON.parse(res.data);
        if (d.code === 200 || d.code === 0) resolve(d.data);
        else reject(d);
      },
      fail: reject
    });
  });

module.exports = { request, upload };
