package Service;

import Entity.CartEntity;
import Entity.CartItem;
import Entity.ProductEntity;
import Model.CartItemResponse;
import Model.CartResponse;
import Model.CreateCartRequest;
import Repository.CartRepository;
import Repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository,
                       ProductService productService,
                       ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productService = productService;
        this.productRepository = productRepository;
    }

    public CartResponse createCart(CreateCartRequest createCartRequest) {
        if (createCartRequest == null || createCartRequest.getCartItems() == null || createCartRequest.getCartItems().isEmpty()) {
            throw new IllegalArgumentException("Cart must contain at least one item");
        }

        List<CartItemResponse> cartResponseItems = new ArrayList<>();
        Map<Long, ProductEntity> products = new HashMap<>();
        Map<Long, Integer> requestedQuantity = new HashMap<>();
        double totalPrice = 0.0;

        for (CartItem cartItem : createCartRequest.getCartItems()) {
            if (cartItem.getProductId() == null) {
                throw new IllegalArgumentException("Product id is required");
            }

            if (cartItem.getQuantity() == null || cartItem.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than zero");
            }

            ProductEntity product = productService.getProductById(cartItem.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product with id " + cartItem.getProductId() + " not found"));

            products.put(product.getId(), product);
            requestedQuantity.put(product.getId(), requestedQuantity.getOrDefault(product.getId(), 0) + cartItem.getQuantity());

            CartItemResponse cartItemResponse = new CartItemResponse();
            cartItemResponse.setProductId(product.getId());
            cartItemResponse.setName(product.getName());
            cartItemResponse.setPrice(product.getPrice());
            cartItemResponse.setQuantity(cartItem.getQuantity());

            cartResponseItems.add(cartItemResponse);
            totalPrice += product.getPrice() * cartItem.getQuantity();
        }

        for (Map.Entry<Long, Integer> entry : requestedQuantity.entrySet()) {
            ProductEntity product = products.get(entry.getKey());

            if (product.getQuantity() < entry.getValue()) {
                throw new IllegalArgumentException("Product with id " + product.getId() + " has insufficient quantity");
            }
        }

        CartEntity cartEntity = new CartEntity();
        cartEntity.setCartItems(createCartRequest.getCartItems());
        cartEntity = cartRepository.save(cartEntity);

        for (Map.Entry<Long, Integer> entry : requestedQuantity.entrySet()) {
            ProductEntity product = products.get(entry.getKey());
            product.setQuantity(product.getQuantity() - entry.getValue());
            productRepository.save(product);
        }

        CartResponse cartResponse = new CartResponse();
        cartResponse.setId(cartEntity.getId());
        cartResponse.setCartItems(cartResponseItems);
        cartResponse.setTotalPrice(totalPrice);

        return cartResponse;
    }

    public Optional<CartResponse> getCartById(Long id) {
        return cartRepository.findById(id)
                .map(cartEntity -> {
                    CartResponse cartResponse = new CartResponse();
                    List<CartItemResponse> cartResponseItems = new ArrayList<>();
                    double totalPrice = 0.0;

                    for (CartItem cartItem : cartEntity.getCartItems()) {
                        ProductEntity product = productService.getProductById(cartItem.getProductId())
                                .orElseThrow(() -> new IllegalStateException("Product with id " + cartItem.getProductId() + " not found"));

                        CartItemResponse cartItemResponse = new CartItemResponse();
                        cartItemResponse.setProductId(product.getId());
                        cartItemResponse.setName(product.getName());
                        cartItemResponse.setPrice(product.getPrice());
                        cartItemResponse.setQuantity(cartItem.getQuantity());

                        cartResponseItems.add(cartItemResponse);
                        totalPrice += product.getPrice() * cartItem.getQuantity();
                    }

                    cartResponse.setId(cartEntity.getId());
                    cartResponse.setCartItems(cartResponseItems);
                    cartResponse.setTotalPrice(totalPrice);

                    return cartResponse;
                });
    }
}
