package com.ecommerce;

import com.ecommerce.dao.UserDao;
import com.ecommerce.dao.ProductDao;
import com.ecommerce.dao.OrderDao;
import com.ecommerce.model.User;
import com.ecommerce.model.Product;
import com.ecommerce.model.CartItem;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainApp {
	private static UserDao userDao;
	private static ProductDao productDao;
	private static OrderDao orderDao;
	private static User currentUser = null;
	private static List<CartItem> cart = new ArrayList<>();

	public static void main(String[] args) {
		try (Connection conn = DatabaseManager.getConnection()) {
			userDao = new UserDao(conn);
			productDao = new ProductDao(conn);
			orderDao = new OrderDao(conn);

			Scanner scanner = new Scanner(System.in);
			while (true) {
				if (currentUser == null) {
					showLoginMenu(scanner);
				} else {
					if ("admin".equals(currentUser.getRole())) {
						showAdminMenu(scanner);
					} else {
						showCustomerMenu(scanner);
					}
				}
			}
		} catch (SQLException e) {
			System.err.println("Application startup failed. Could not connect to the database.");
			e.printStackTrace();
		} finally {
			DatabaseManager.closeConnection();
		}
	}

	private static void showLoginMenu(Scanner scanner) {
		System.out.println("\n--- Welcome to Mini Amazon ---");
		System.out.println("1. Login");
		System.out.println("2. Register");
		System.out.println("3. Exit");
		System.out.print("Choose an option: ");

		int choice = scanner.nextInt();
		scanner.nextLine(); // Consume\ newline

		switch (choice) {
		case 1:
			login(scanner);
			break;
		case 2:
			register(scanner);
			break;
		case 3:
			System.out.println("Thank you for visiting. Goodbye!");
			System.exit(0);
			break;
		default:
			System.out.println("Invalid option. Please try again.");
		}
	}

	private static void showAdminMenu(Scanner scanner) {
		System.out.println("\n--- Admin Dashboard ---");
		System.out.println("Welcome, " + currentUser.getUsername());
		System.out.println("1. Add Product");
		System.out.println("2. Update Product");
		System.out.println("3. View All Products");
		System.out.println("4. Track Sales");
		System.out.println("5. Logout");
		System.out.print("Choose an option: ");

		int choice = scanner.nextInt();
		scanner.nextLine();

		switch (choice) {
		case 1:
			addProduct(scanner);
			break;
		case 2:
			updateProduct(scanner);
			break;
		case 3:
			viewAllProducts();
			break;
		case 4:
			trackSales();
			break;
		case 5:
			logout();
			break;
		default:
			System.out.println("Invalid option.");
		}
	}

	private static void showCustomerMenu(Scanner scanner) {
		System.out.println("\n--- Customer Menu ---");
		System.out.println("Welcome, " + currentUser.getUsername());
		System.out.println("1. Browse Products");
		System.out.println("2. Add to Cart");
		System.out.println("3. View Cart");
		System.out.println("4. Remove from Cart");
		System.out.println("5. Place Order");
		System.out.println("6. View Order History");
		System.out.println("7. Logout");
		System.out.print("Choose an option: ");

		int choice = scanner.nextInt();
		scanner.nextLine();

		switch (choice) {
		case 1:
			viewAllProducts();
			break;
		case 2:
			addToCart(scanner);
			break;
		case 3:
			viewCart();
			break;
		case 4:
			removeFromCart(scanner);
			break;
		case 5:
			placeOrder(scanner);
			break;
		case 6:
			viewOrderHistory();
			break;
		case 7:
			logout();
			break;
		default:
			System.out.println("Invalid option.");
		}
	}

	// --- User Management ---
	private static void login(Scanner scanner) {
		System.out.print("Enter username: ");
		String username = scanner.nextLine();
		System.out.print("Enter password: ");
		String password = scanner.nextLine();

		try {
			currentUser = userDao.login(username, password);
			if (currentUser != null) {
				System.out.println("Login successful! Welcome " + currentUser.getUsername());
			} else {
				System.out.println("Invalid username or password.");
			}
		} catch (SQLException e) {
			System.out.println("Login failed due to a database error.");
			e.printStackTrace();
		}
	}

	private static void register(Scanner scanner) {
		System.out.print("Enter username: ");
		String username = scanner.nextLine();
		System.out.print("Enter password: ");
		String password = scanner.nextLine();
		System.out.print("Enter email: ");
		String email = scanner.nextLine();

		try {
			User newUser = new User(0, username, password, email, "customer");
			if (userDao.register(newUser)) {
				System.out.println("Registration successful! Please login.");
			} else {
				System.out.println("Registration failed. Username or email might already exist.");
			}
		} catch (SQLException e) {
			System.out.println("Registration failed due to a database error.");
			e.printStackTrace();
		}
	}

	private static void logout() {
		currentUser = null;
		cart.clear();
		System.out.println("You have been logged out.");
	}

	// --- Product & Admin ---
	private static void viewAllProducts() {
		try {
			List<Product> products = productDao.getAllProducts();
			System.out.println("\n--- Available Products ---");
			if (products.isEmpty()) {
				System.out.println("No products available at the moment.");
			} else {
				products.forEach(System.out::println);
			}
		} catch (SQLException e) {
			System.out.println("Could not fetch products.");
			e.printStackTrace();
		}
	}

	private static void addProduct(Scanner scanner) {
		try {
			System.out.print("Enter product name: ");
			String name = scanner.nextLine();
			System.out.print("Enter description: ");
			String description = scanner.nextLine();
			System.out.print("Enter price: ");
			double price = scanner.nextDouble();
			System.out.print("Enter stock quantity: ");
			int stock = scanner.nextInt();
			scanner.nextLine(); // consume newline
			System.out.print("Enter category: ");
			String category = scanner.nextLine();

			Product product = new Product(0, name, description, price, stock, category);
			productDao.addProduct(product);
			System.out.println("Product added successfully!");

		} catch (Exception e) {
			System.out.println("Invalid input. Please try again.");
			e.printStackTrace();
		}
	}

	private static void updateProduct(Scanner scanner) {
		try {
			viewAllProducts();
			System.out.print("\nEnter the ID of the product to update: ");
			int productId = scanner.nextInt();
			scanner.nextLine();

			Product product = productDao.getProductById(productId);
			if (product == null) {
				System.out.println("Product not found.");
				return;
			}

			System.out.print("Enter new price (current: " + product.getPrice() + "): ");
			double newPrice = scanner.nextDouble();
			System.out.print("Enter new stock quantity (current: " + product.getStockQuantity() + "): ");
			int newStock = scanner.nextInt();
			scanner.nextLine();

			product.setPrice(newPrice);
			product.setStockQuantity(newStock);
			productDao.updateProduct(product);
			System.out.println("Product updated successfully!");

		} catch (Exception e) {
			System.out.println("Invalid input or database error.");
			e.printStackTrace();
		}
	}

	private static void trackSales() {
		try {
			orderDao.getSalesData().forEach((k, v) -> System.out.printf("Product: %-20s | Total Sold: %d%n", k, v));
		} catch (SQLException e) {
			System.out.println("Error fetching sales data.");
			e.printStackTrace();
		}
	}

	// --- Cart & Customer ---
	private static void addToCart(Scanner scanner) {
		viewAllProducts();
		try {
			System.out.print("\nEnter Product ID to add to cart: ");
			int productId = scanner.nextInt();
			System.out.print("Enter quantity: ");
			int quantity = scanner.nextInt();
			scanner.nextLine();

			Product product = productDao.getProductById(productId);
			if (product != null && product.getStockQuantity() >= quantity) {
				// Check if product is already in cart
				for (CartItem item : cart) {
					if (item.getProduct().getProductId() == productId) {
						item.setQuantity(item.getQuantity() + quantity);
						System.out.println("Updated quantity for " + product.getName() + " in your cart.");
						return;
					}
				}
				// Add new item to cart
				cart.add(new CartItem(product, quantity));
				System.out.println(quantity + " x " + product.getName() + " added to cart.");
			} else {
				System.out.println("Product not found or insufficient stock.");
			}
		} catch (Exception e) {
			System.out.println("Invalid input.");
			scanner.nextLine();
		}
	}

	private static void viewCart() {
		System.out.println("\n--- Your Shopping Cart ---");
		if (cart.isEmpty()) {
			System.out.println("Your cart is empty.");
		} else {
			double total = 0;
			for (CartItem item : cart) {
				System.out.println(item);
				total += item.getTotalPrice();
			}
			System.out.println("-------------------------------------");
			System.out.printf("Total Cart Value: $%.2f%n", total);
		}
	}

	private static void removeFromCart(Scanner scanner) {
		viewCart();
		if (cart.isEmpty())
			return;

		try {
			System.out.print("\nEnter Product ID to remove from cart: ");
			int productId = scanner.nextInt();
			scanner.nextLine();

			cart.removeIf(item -> item.getProduct().getProductId() == productId);
			System.out.println("Product removed from cart if it existed.");

		} catch (Exception e) {
			System.out.println("Invalid input.");
			scanner.nextLine();
		}
	}

	private static void placeOrder(Scanner scanner) {
		viewCart();
		if (cart.isEmpty()) {
			System.out.println("Cannot place an order with an empty cart.");
			return;
		}

		System.out.print("Choose payment method (1. Cash on Delivery, 2. Card): ");
		int choice = scanner.nextInt();
		scanner.nextLine();
		String paymentMethod = (choice == 1) ? "Cash on Delivery" : "Card";

		try {
			int orderId = orderDao.placeOrder(currentUser.getUserId(), cart, paymentMethod);
			if (orderId != -1) {
				System.out.println("Order placed successfully! Your Order ID is: " + orderId);
				cart.clear(); // Empty the cart after successful order
			} else {
				System.out.println("Order placement failed. Some products may be out of stock.");
			}
		} catch (SQLException e) {
			System.out.println("Order failed due to a database error.");
			e.printStackTrace();
		}
	}

	private static void viewOrderHistory() {
		try {
			orderDao.getOrderHistory(currentUser.getUserId());
		} catch (SQLException e) {
			System.out.println("Could not retrieve order history.");
			e.printStackTrace();
		}
	}
}
