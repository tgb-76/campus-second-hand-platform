package com.campus.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.market.entity.Favorite;
import com.campus.market.entity.Item;
import com.campus.market.mapper.FavoriteMapper;
import com.campus.market.mapper.ItemMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/** 收藏服务：toggle 收藏/取消，返回是否已收藏 */
@Service
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final ItemMapper itemMapper;

    public FavoriteService(FavoriteMapper favoriteMapper, ItemMapper itemMapper) {
        this.favoriteMapper = favoriteMapper;
        this.itemMapper = itemMapper;
    }

    public boolean toggle(Long userId, Long itemId) {
        Favorite f = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getItemId, itemId));
        if (f != null) {
            favoriteMapper.deleteById(f.getId());
            return false;
        }
        f = new Favorite();
        f.setUserId(userId);
        f.setItemId(itemId);
        favoriteMapper.insert(f);
        return true;
    }

    public List<Item> myFavorites(Long userId) {
        List<Favorite> fs = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).orderByDesc(Favorite::getCreateTime));
        return fs.stream().map(f -> itemMapper.selectById(f.getItemId()))
                .collect(Collectors.toList());
    }
}
