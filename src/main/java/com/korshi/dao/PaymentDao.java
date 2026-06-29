package com.korshi.dao;

import com.korshi.model.Payment;

import java.sql.Connection;

public interface PaymentDao {

    Payment save(Connection connection, Payment payment);
}
