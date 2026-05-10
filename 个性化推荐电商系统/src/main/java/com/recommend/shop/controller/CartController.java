package com.recommend.shop.controller;

import com.recommend.shop.common.BusinessException;
import com.recommend.shop.entity.Cart;
import com.recommend.shop.entity.Item;
import com.recommend.shop.entity.ItemSpec;
import com.recommend.shop.service.CartService;
import com.recommend.shop.service.ItemService;
import com.recommend.shop.util.PaginationUtils;
import com.recommend.shop.util.Serializer;
import com.recommend.shop.util.TypeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController extends BaseController {

    private final CartService cartService;
    private final ItemService itemService;
    private final Serializer serializer;

    @GetMapping
    public Map<String, Object> list(@RequestParam Map<String, String> params) {
        int page = PaginationUtils.parsePage(params.get("page"));
        int pageSize = PaginationUtils.parsePageSize(params.get("page_size"));
        List<Cart> items = cartService.listCartItems(currentUserId());
        int total = items.size();
        int start = Math.max(0, (page - 1) * pageSize);
        int end = Math.min(total, start + pageSize);
        List<Cart> sliced = start >= end ? List.of() : items.subList(start, end);
        List<Map<String, Object>> rows = sliced.stream().map(this::buildCartItem).toList();
        return success(PaginationUtils.buildPagination(page, pageSize, total, rows));
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody Map<String, Object> payload) {
        requireFields(payload, "item_id");
        Long itemId = TypeUtils.toLong(payload.get("item_id"));
        Long itemSpecId = TypeUtils.toLong(payload.get("item_spec_id"));
        Integer quantity = TypeUtils.toInt(payload.get("quantity"));
        Cart cart = cartService.addCartItem(currentUserId(), itemId, itemSpecId, quantity == null ? 1 : quantity);
        return success(buildCartItem(cart));
    }

    @PutMapping("/{cartId}")
    public Map<String, Object> update(@PathVariable Long cartId, @RequestBody Map<String, Object> payload) {
        Cart cart = cartService.getCartItem(cartId, currentUserId());
        if (cart == null) {
            throw new BusinessException("cart_item_not_found");
        }
        return success(buildCartItem(cartService.updateCartItem(cart, payload)));
    }

    @DeleteMapping("/{cartId}")
    public Map<String, Object> delete(@PathVariable Long cartId) {
        Cart cart = cartService.getCartItem(cartId, currentUserId());
        if (cart == null) {
            throw new BusinessException("cart_item_not_found");
        }
        cartService.removeCartItem(cart);
        return success(buildCartItem(cart));
    }

    @PatchMapping("/{cartId}/select")
    public Map<String, Object> select(@PathVariable Long cartId, @RequestBody(required = false) Map<String, Object> payload) {
        Cart cart = cartService.getCartItem(cartId, currentUserId());
        if (cart == null) {
            throw new BusinessException("cart_item_not_found");
        }
        boolean selected = payload == null || Boolean.TRUE.equals(TypeUtils.toBool(payload.get("selected")));
        return success(buildCartItem(cartService.toggleSelection(cart, selected)));
    }

    @PatchMapping("/select-all")
    public Map<String, Object> selectAll(@RequestBody Map<String, Object> payload) {
        requireFields(payload, "selected");
        boolean selected = Boolean.TRUE.equals(TypeUtils.toBool(payload.get("selected")));
        cartService.selectAll(currentUserId(), selected);
        return success(null);
    }

    @DeleteMapping("/selected")
    public Map<String, Object> clearSelected() {
        cartService.clearSelected(currentUserId());
        return success(null);
    }

    private Map<String, Object> buildCartItem(Cart cartItem) {
        Item product = itemService.getItemById(cartItem.getItemId(), false);
        ItemSpec spec = null;
        if (cartItem.getItemSpecId() != null) {
            spec = itemService.getItemSpecById(cartItem.getItemSpecId());
        }
        BigDecimal price = product == null || product.getPrice() == null ? BigDecimal.ZERO : product.getPrice();
        if (spec != null && spec.getPriceAdjust() != null) {
            price = price.add(spec.getPriceAdjust());
        }
        BigDecimal subtotal = price.multiply(BigDecimal.valueOf(cartItem.getQuantity() == null ? 0 : cartItem.getQuantity()));

        Map<String, Object> data = new LinkedHashMap<>(serializer.toMap(cartItem));
        data.put("product", product);
        data.put("spec", spec);
        data.put("price", price.doubleValue());
        data.put("subtotal", subtotal.doubleValue());
        return data;
    }
}
