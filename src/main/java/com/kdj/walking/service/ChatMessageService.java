package com.kdj.walking.service;

import com.kdj.walking.exception.ResourceNotFoundException;
import com.kdj.walking.domain.chat.ChatMessage;
import com.kdj.walking.domain.chat.ChatMessageRepository;
import com.kdj.walking.domain.chat.ChatRoom;
import com.kdj.walking.domain.chat.ChatRoomRepository;
import com.kdj.walking.domain.member.Member;
import com.kdj.walking.web.dto.chat.ChatMessageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatMessageService {
    private final ChatMessageRepository chatMessageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final MemberService memberService;

    public ChatMessageResponse send(
            Long roomId,
            Long memberId,
            String content
    ) {
        Member sender = memberService.findById(memberId);

        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("채팅방을 찾을 수 없습니다."));

        ChatMessage message = ChatMessage.create(
                chatRoom,
                sender,
                content
        );

        ChatMessage savedMessage = chatMessageRepository.save(message);

        return new ChatMessageResponse(
                savedMessage.getId(),
                savedMessage.getSender().getId(),
                savedMessage.getSender().getName(),
                savedMessage.getContent(),
                savedMessage.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public Slice<ChatMessageResponse> getRecentMessages(Long roomId) {
        Slice<ChatMessage> chatMessages =
                chatMessageRepository.findByChatRoomIdOrderByIdDesc(
                        roomId,
                        PageRequest.of(0, 30)
                );

        return chatMessages.map(message ->
                new ChatMessageResponse(
                        message.getId(),
                        message.getSender().getId(),
                        message.getSender().getName(),
                        message.getContent(),
                        message.getCreatedAt()
                )
        );
    }

    @Transactional(readOnly = true)
    public Slice<ChatMessageResponse> getPreviousMessages(
            Long roomId,
            Long before
    ) {
        Slice<ChatMessage> chatMessages =
                chatMessageRepository.findByChatRoomIdAndIdLessThanOrderByIdDesc(
                        roomId,
                        before,
                        PageRequest.of(0, 30)
                );

        return chatMessages.map(message ->
                new ChatMessageResponse(
                        message.getId(),
                        message.getSender().getId(),
                        message.getSender().getName(),
                        message.getContent(),
                        message.getCreatedAt()
                )
        );
    }
}
