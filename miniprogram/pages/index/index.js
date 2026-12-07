const { request } = require('../../utils/request');
const app = getApp();

const COND = { 0: '全新', 1: '九成新', 2: '八成新', 3: '七成新及以下' };

// 数据库存的是 /uploads/xx 相对路径，必须拼上后端地址才能显示
const absUrl = u => (u && !u.startsWith('http')) ? app.globalData.BASE_URL + u : u;

Page({
  data: { cats: [], items: [], kw: '', curCat: 0 },
  onShow() {
    this.loadCats();
    this.loadItems();
  },
  loadCats() {
    request('/api/category/list').then(cats => this.setData({ cats }));
  },
  loadItems() {
    const q = '/api/item/search?pageSize=50&keyword=' + encodeURIComponent(this.data.kw) +
      (this.data.curCat ? '&categoryId=' + this.data.curCat : '');
    request(q).then(page => {
      const rows = page.records || page || [];
      rows.forEach(it => {
        it.condText = COND[it.cond];
        if (it.images) it.images = absUrl(it.images.split(',')[0]);
      });
      this.setData({ items: rows });
    });
  },
  onSearch(e) { this.setData({ kw: e.detail.value }); this.loadItems(); },
  pickCat(e) {
    this.setData({ curCat: Number(e.currentTarget.dataset.id) });
    this.loadItems();
  },
  goDetail(e) { wx.navigateTo({ url: '/pages/detail/detail?id=' + e.currentTarget.dataset.id }); }
});
