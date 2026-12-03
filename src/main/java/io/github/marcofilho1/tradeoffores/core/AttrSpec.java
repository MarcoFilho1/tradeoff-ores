package io.github.marcofilho1.tradeoffores.core;

/** attributeId has no namespace, for example "block_break_speed". */
public record AttrSpec(String attributeId, double amount, AttrOp op) {}
