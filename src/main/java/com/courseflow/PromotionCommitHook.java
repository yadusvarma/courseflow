package com.courseflow;

@FunctionalInterface
interface PromotionCommitHook {
    void afterPromotion(String learnerId);
}
