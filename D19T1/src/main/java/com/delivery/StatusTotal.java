package com.delivery;

import java.math.BigDecimal;

public record StatusTotal(Status status, long orders, BigDecimal revenue) { }
