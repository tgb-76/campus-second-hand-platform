const { request, upload } = require('../../utils/request');

Page({
  data: { imgs: [], cats: [], conds: ['全新', '九成新', '八成新', '七成新及以下'], cond: null, catName: '', form: {} },
  onShow() {
    request('/api/category/list').then(cats => this.setData({ cats }));
  },
  onInput(e) { this.setData({ ['form.' + e.currentTarget.dataset.k]: e.detail.value }); },
  pickCond(e) { this.setData({ cond: Number(e.detail.value) }); },
  pickCat(e) {
    const c = this.data.cats[Number(e.detail.value)];
    this.setData({ catName: c.name, form: Object.assign({}, this.data.form, { categoryId: c.id }) });
  },
  choose() {
    wx.chooseMedia({ count: 3 - this.data.imgs.length, mediaType: ['image'] }).then(r => {
      const tasks = r.tempFiles.map(f => upload(f.tempFilePath));
      Promise.all(tasks).then(urls => this.setData({ imgs: this.data.imgs.concat(urls) }));
    });
  },
  delImg(e) {
    const imgs = this.data.imgs.slice();
    imgs.splice(e.currentTarget.dataset.i, 1);
    this.setData({ imgs });
  },
  submit() {
    const f = this.data.form;
    if (!f.title || !f.price) return wx.showToast({ title: '请填写标题和价格', icon: 'none' });
    f.images = this.data.imgs.join(',');
    f.cond = this.data.cond == null ? 1 : this.data.cond;
    request('/api/item/publish', 'POST', f).then(() => {
      wx.showToast({ title: '已提交审核', icon: 'success' });
      setTimeout(() => wx.switchTab({ url: '/pages/index/index' }), 800);
    });
  }
});
