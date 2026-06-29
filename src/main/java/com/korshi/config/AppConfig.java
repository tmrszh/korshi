package com.korshi.config;

import com.korshi.dao.*;
import com.korshi.dao.impl.*;
import com.korshi.dao.pool.ConnectionPool;
import com.korshi.dao.pool.CustomConnectionPool;
import com.korshi.service.BookingService;
import com.korshi.service.ItemService;
import com.korshi.service.ReviewService;
import com.korshi.service.UserService;
import com.korshi.service.impl.BookingServiceImpl;
import com.korshi.service.impl.ItemServiceImpl;
import com.korshi.service.impl.ReviewServiceImpl;
import com.korshi.service.impl.UserServiceImpl;
import com.korshi.service.pricing.PricingStrategy;
import com.korshi.service.pricing.WeeklyDiscountPricingStrategy;
import com.korshi.util.ImageStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * Root Spring application context: connection pool, DAOs, services.
 * No web-related beans are defined here — those live in {@link WebConfig}.
 */
@Configuration
@PropertySource("classpath:application.properties")
public class AppConfig {

    @Value("${db.driver}") private String dbDriver;
    @Value("${db.url}") private String dbUrl;
    @Value("${db.user}") private String dbUser;
    @Value("${db.password}") private String dbPassword;
    @Value("${pool.minSize}") private int poolMinSize;
    @Value("${pool.maxSize}") private int poolMaxSize;
    @Value("${pool.connectionTimeoutMs}") private long poolTimeoutMs;
    private final String uploadDir = com.korshi.util.UploadPaths.resolveUploadDir();
    @Value("${upload.maxFileSizeBytes}") private long maxFileSizeBytes;

    @Bean(destroyMethod = "shutdown")
    public ConnectionPool connectionPool() {
        return new CustomConnectionPool(dbDriver, dbUrl, dbUser, dbPassword, poolMinSize, poolMaxSize, poolTimeoutMs);
    }

    @Bean
    public UserDao userDao(ConnectionPool pool) {
        return new JdbcUserDao(pool);
    }

    @Bean
    public ItemDao itemDao(ConnectionPool pool) {
        return new JdbcItemDao(pool);
    }

    @Bean
    public ItemCopyDao itemCopyDao(ConnectionPool pool) {
        return new JdbcItemCopyDao(pool);
    }

    @Bean
    public BookingDao bookingDao(ConnectionPool pool) {
        return new JdbcBookingDao(pool);
    }

    @Bean
    public CategoryDao categoryDao(ConnectionPool pool) {
        return new JdbcCategoryDao(pool);
    }

    @Bean
    public PaymentDao paymentDao() {
        return new JdbcPaymentDao();
    }

    @Bean
    public ReviewDao reviewDao(ConnectionPool pool) {
        return new JdbcReviewDao(pool);
    }

    @Bean
    public PricingStrategy pricingStrategy() {
        return new WeeklyDiscountPricingStrategy();
    }

    @Bean
    public UserService userService(UserDao userDao) {
        return new UserServiceImpl(userDao);
    }

    @Bean
    public ItemService itemService(ItemDao itemDao, ItemCopyDao itemCopyDao, CategoryDao categoryDao) {
        return new ItemServiceImpl(itemDao, itemCopyDao, categoryDao);
    }

    @Bean
    public BookingService bookingService(ConnectionPool pool, BookingDao bookingDao, ItemCopyDao itemCopyDao,
                                          ItemDao itemDao, PaymentDao paymentDao, PricingStrategy pricingStrategy) {
        return new BookingServiceImpl(pool, bookingDao, itemCopyDao, itemDao, paymentDao, pricingStrategy);
    }

    @Bean
    public ReviewService reviewService(ReviewDao reviewDao, BookingDao bookingDao, ItemCopyDao itemCopyDao) {
        return new ReviewServiceImpl(reviewDao, bookingDao, itemCopyDao);
    }

    @Bean
    public ImageStorageService imageStorageService() {
        return new ImageStorageService(uploadDir, maxFileSizeBytes);
    }
}
