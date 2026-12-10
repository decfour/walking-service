package com.kdj.walking.domain.community;

import com.kdj.walking.domain.member.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
    boolean existsByMemberAndPost(Member member, Post post);

    void deleteByPostId(Long postId);

}
