package com.campus.market.controller;

import com.campus.market.common.Result;
import com.campus.market.service.FavoriteService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/** 收藏接口 */
@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/toggle")
    public Result<Boolean> toggle(@RequestParam Long itemId, HttpServletRequest req) {
        return Result.ok(favoriteService.toggle((Long) req.getAttribute("userId"), itemId));
    }

    @GetMapping("/my")
    public Result<?> my(HttpServletRequest req) {
        return Result.ok(favoriteService.myFavorites((Long) req.getAttribute("userId")));
    }
}
