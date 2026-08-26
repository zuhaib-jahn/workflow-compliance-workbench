package com.zuhaibjahn.workflow.model;

import org.junit.Assert;
import org.junit.Test;

public class UserTest {

    @Test
    public void userShouldReturnGivenId() {
        User user = new User("u1");
        Assert.assertEquals("u1", user.getId());
    }
}
