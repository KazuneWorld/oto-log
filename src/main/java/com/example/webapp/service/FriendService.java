
package com.example.webapp.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.webapp.entity.Friend;
import com.example.webapp.mapper.FriendMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FriendService {

    private final FriendMapper friendMapper;

    // 自分のフレンド一覧を取得する
    public List<Friend> getFriendList(String userId) {
        return friendMapper.findFriendsByUserId(userId);
    }

}
