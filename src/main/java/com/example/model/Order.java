package com.example.model;// Order.java - คลาสคำสั่งซื้อ
import java.util.ArrayList;
import java.util.List;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Order {
    private List<Product> products;
    private Map<Product, Integer> quantities;
    private Member member;
    private boolean isDineIn;
    private double totalPrice;
    private double memberDiscount;
    private boolean hasWednesdayPromo;
    private boolean hasFreePizza;


    // Constructor
    public Order() {
        this.products = new ArrayList<>();
        this.quantities = new HashMap<>();
        this.member = null;
        this.isDineIn = true;
        this.totalPrice = 0;
        this.memberDiscount = 0;
        this.hasWednesdayPromo = false;
        this.hasFreePizza = false;
    }

    // Method เพิ่มสินค้า
    public void addProduct(Product product, int quantity) {
        if (quantities.containsKey(product)) {
            quantities.put(product, quantities.get(product) + quantity);
        } else {
            products.add(product);
            quantities.put(product, quantity);
        }
        calculateTotal();
    }

    // Method ลบสินค้า
    public void removeProduct(Product product) {
        products.remove(product);
        quantities.remove(product);
        calculateTotal();
    }

    // Method คำนวณราคารวม
    public void calculateTotal() {
        double subtotal = 0;
        double foodTotal = 0;
        double drinkTotal = 0;

        // คำนวณราคาสินค้า
        for (Product product : products) {
            int quantity = quantities.get(product);
            double productTotal = product.getPrice() * quantity;
            subtotal += productTotal;

            if (product.getType().equals("อาหาร")) {
                foodTotal += productTotal;
            } else if (product.getType().equals("เครื่องดื่ม")) {
                drinkTotal += productTotal;
            }
        }

        // คำนวณส่วนลดสมาชิก
        memberDiscount = 0;
        if (member != null && !member.isExpired()) {
            if (member.isBirthday() && foodTotal > 0 && drinkTotal > 0) {
                // วันเกิด ลด 15% ทั้งหมด (ต้องมีทั้งอาหารและเครื่องดื่ม)
                memberDiscount = subtotal * 0.15;
            } else if (foodTotal > 0) {
                // ลด 10% เฉพาะอาหาร
                memberDiscount = foodTotal * 0.10;
            }
        }

        hasFreePizza = false;
        if (isDineIn && foodTotal >= 1000) {
            hasFreePizza = true;
        }

        // เช็คโปรโมชั่นวันพุธ
        hasWednesdayPromo = false;
        if (isDineIn && LocalDate.now().getDayOfWeek() == DayOfWeek.WEDNESDAY
                && subtotal >= 1000) {
            hasWednesdayPromo = true;
        }


        totalPrice = subtotal - memberDiscount;


    }

    public boolean hasFreePizza() {
        return hasFreePizza;
    }

    // Getter methods
    public List<Product> getProducts() {
        return products;
    }

    public Map<Product, Integer> getQuantities() {
        return quantities;
    }

    public Member getMember() {
        return member;
    }

    public boolean isDineIn() {
        return isDineIn;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public double getMemberDiscount() {
        return memberDiscount;
    }

    public boolean hasWednesdayPromo() {
        return hasWednesdayPromo;
    }

    // Setter methods
    public void setMember(Member member) {
        this.member = member;
        calculateTotal();
    }

    public void setDineIn(boolean isDineIn) {
        this.isDineIn = isDineIn;
        calculateTotal();
    }

    // Method คำนวณราคาก่อนส่วนลด
    public double getSubtotal() {
        double subtotal = 0;
        for (Product product : products) {
            subtotal += product.getPrice() * quantities.get(product);
        }
        return subtotal;
    }

    // Method เคลียร์ออเดอร์
    public void clear() {
        products.clear();
        quantities.clear();
        member = null;
        totalPrice = 0;
        memberDiscount = 0;
        hasWednesdayPromo = false;
        hasFreePizza = false;
    }


}