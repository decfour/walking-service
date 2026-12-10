package com.kdj.walking.service;

import com.kdj.walking.exception.ResourceNotFoundException;
import com.kdj.walking.domain.cart.Cart;
import com.kdj.walking.domain.cart.CartItem;
import com.kdj.walking.domain.cart.CartItemRepository;
import com.kdj.walking.domain.cart.CartRepository;
import com.kdj.walking.domain.item.Item;
import com.kdj.walking.domain.item.ItemRepository;
import com.kdj.walking.domain.member.Member;
import com.kdj.walking.domain.member.MemberRepository;
import com.kdj.walking.exception.NotEnoughStockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MemberRepository memberRepository;
    private final ItemRepository itemRepository;

    public List<CartItem> findItem(Long memberId) {
        return cartRepository.findByMemberId(memberId)
                .map(cart -> cartItemRepository.findAllByCartId(cart.getId()))
                .orElse(Collections.emptyList());
    }

    @Transactional
    public void addItem(Long memberId, Long itemId, int quantity) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("회원이 존재하지 않습니다 id=" + memberId));
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("상품이 존재하지 않습니다 id=" + itemId));
        Cart cart = cartRepository.findByMemberId(memberId)
                .orElseGet(() -> cartRepository.save(Cart.create(member)));

        Optional<CartItem> existingItem =
                cartItemRepository.findByCartIdAndItemId(cart.getId(), item.getId());

        int requestedQuantity = existingItem
                .map(cartItem -> cartItem.getQuantity() + quantity)
                .orElse(quantity);

        if (requestedQuantity > item.getStock()) {
            throw new NotEnoughStockException("재고가 부족합니다. (재고: " + item.getStock() + "개)");
        }

        if (existingItem.isPresent()) {
            existingItem.get().addQuantity(quantity);
        } else {
            cartItemRepository.save(CartItem.create(cart, item, quantity));
        }
    }

    @Transactional
    public void deleteItem(Long memberId, Long cartItemId) {
        CartItem cartItem = cartItemRepository.findByIdAndMemberId(cartItemId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("상품이 없습니다."));

        cartItemRepository.delete(cartItem);
    }

    @Transactional
    public void clearItem(Long memberId) {
        Cart cart = cartRepository.findByMemberId(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("장바구니가 없습니다."));

        cartItemRepository.deleteByCartId(cart.getId());
    }
}
