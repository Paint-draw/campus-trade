package com.campus.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.common.result.PageResult;
import com.campus.user.entity.UserFollow;
import com.campus.user.vo.FollowVO;

public interface UserFollowService extends IService<UserFollow> {

    /** 关注用户 */
    void follow(Long followerId, Long followeeId);

    /** 取消关注 */
    void unfollow(Long followerId, Long followeeId);

    /** 查询是否已关注 */
    Boolean isFollowing(Long followerId, Long followeeId);

    /** 我的关注列表 */
    PageResult<FollowVO> getFollowingList(Long userId, Integer page, Integer size);

    /** 我的粉丝列表 */
    PageResult<FollowVO> getFollowerList(Long userId, Integer page, Integer size);

    /** 获取关注数 */
    Long getFollowingCount(Long userId);

    /** 获取粉丝数 */
    Long getFollowerCount(Long userId);
}
