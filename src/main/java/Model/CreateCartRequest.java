package Model;

import Entity.CartItem;
import Entity.ProductEntity;

import java.util.List;

public class CreateCartRequest {

    private List<CartItem> cartItems;

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

}