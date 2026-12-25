CREATE DATABASE pharmacy;

USE pharmacy;

CREATE TABLE `role` (
    `role_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `role` VARCHAR(255) NOT NULL
);

CREATE TABLE `category` (
    `category_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `category` VARCHAR(255) NOT NULL
);

CREATE TABLE `users` (
    `user_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(255) NOT NULL,
    `email` VARCHAR(255) NOT NULL,
    `phone` VARCHAR(255) NOT NULL,
    `password_hash` VARCHAR(255) NOT NULL,
    `role_id` BIGINT UNSIGNED NOT NULL,

    FOREIGN KEY (`role_id`) REFERENCES `role`(`role_id`)
);

CREATE TABLE `medicines` (
    `medicine_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `medicine_name` TEXT NULL,
    `category_id` BIGINT UNSIGNED NOT NULL,
    `brand` TEXT NOT NULL,
    `dosage_form` VARCHAR(100) NOT NULL,
    `mrp` DECIMAL(10,2) NOT NULL,
    `schedule_type` TEXT NOT NULL,
    `salt_key` TEXT NOT NULL,
    `pack` BIGINT NOT NULL,
    `uses` TEXT NOT NULL,
    `image_url` TEXT,

    FOREIGN KEY (`category_id`) REFERENCES `category`(`category_id`)
);

CREATE TABLE `causes` (
    `cause_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(255) NOT NULL,
    `description` TEXT NOT NULL
);

CREATE TABLE `address` (
    `address_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `address` VARCHAR(255) NOT NULL,
    `city` VARCHAR(255) NOT NULL,
    `state` VARCHAR(255) NOT NULL,
    `pincode` INT NOT NULL,
    `is_default` BOOLEAN NOT NULL,

    FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`)
);

CREATE TABLE `cart` (
    `cart_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`)
);

CREATE TABLE `cart_items` (
    `cart_item_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `cart_id` BIGINT UNSIGNED NOT NULL,
    `medicine_id` BIGINT UNSIGNED NOT NULL,
    `qty` BIGINT NOT NULL,

    FOREIGN KEY (`cart_id`) REFERENCES `cart`(`cart_id`),
    FOREIGN KEY (`medicine_id`) REFERENCES `medicines`(`medicine_id`)
);

CREATE TABLE `med_causes` (
    `medicine_id` BIGINT UNSIGNED NOT NULL,
    `cause_id` BIGINT UNSIGNED NOT NULL,

    PRIMARY KEY (`medicine_id`, `cause_id`),

    FOREIGN KEY (`medicine_id`) REFERENCES `medicines`(`medicine_id`),
    FOREIGN KEY (`cause_id`) REFERENCES `causes`(`cause_id`)
);

CREATE TABLE `orders` (
    `order_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT UNSIGNED NOT NULL,
    `item_count` BIGINT NOT NULL,
    `total` DECIMAL(10,2) NOT NULL,
    `status` VARCHAR(50) NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`)
);

CREATE TABLE `order_items` (
    `order_item_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `order_id` BIGINT UNSIGNED NOT NULL,
    `medicine_id` BIGINT UNSIGNED NOT NULL,
    `qty` BIGINT NOT NULL,
    `unit_mrp` DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (`order_id`) REFERENCES `orders`(`order_id`),
    FOREIGN KEY (`medicine_id`) REFERENCES `medicines`(`medicine_id`)
);

CREATE TABLE `medicine_batch` (
    `batch_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `medicine_id` BIGINT UNSIGNED NOT NULL,
    `batch_num` VARCHAR(100) NOT NULL,
    `qty` BIGINT NOT NULL,
    `expiry_date` DATE NOT NULL,
    `received_at` DATETIME NOT NULL,

    FOREIGN KEY (`medicine_id`) REFERENCES `medicines`(`medicine_id`)
);

CREATE TABLE `order_item_batch` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `order_item_id` BIGINT UNSIGNED NOT NULL,
    `batch_id` BIGINT UNSIGNED NOT NULL,
    `qty` BIGINT NOT NULL,

    FOREIGN KEY (`order_item_id`) REFERENCES `order_items`(`order_item_id`),
    FOREIGN KEY (`batch_id`) REFERENCES `medicine_batch`(`batch_id`)
);
