package com.poker.model;

import com.poker.common.Constants;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

class GameCommandTest {
    
    @Test
    void testParseCreate() {
        String command = "CREATE ANTE=10 BET=20";
        GameCommand cmd = GameCommand.parse(command);
        
        assertTrue(cmd.isCreate());
        assertEquals(10, cmd.getIntParam(Constants.PARAM_ANTE));
        assertEquals(20, cmd.getIntParam(Constants.PARAM_BET));
    }
    
    @Test
    void testParseJoin() {
        String command = "JOIN GAME=GAME1 NAME=Alice";
        GameCommand cmd = GameCommand.parse(command);
        
        assertTrue(cmd.isJoin());
        assertEquals("GAME1", cmd.getStringParam(Constants.PARAM_GAME));
        assertEquals("Alice", cmd.getStringParam(Constants.PARAM_NAME));
    }
    
    @Test
    void testParseBet() {
        String command = "BET AMOUNT=50";
        GameCommand cmd = GameCommand.parse(command);
        
        assertTrue(cmd.isBet());
        assertEquals(50, cmd.getIntParam(Constants.PARAM_AMOUNT));
    }
    
    @Test
    void testParseDraw() {
        String command = "DRAW CARDS=0,1,2";
        GameCommand cmd = GameCommand.parse(command);
        
        assertTrue(cmd.isDraw());
        List<Integer> indices = cmd.getIntListParam(Constants.PARAM_CARDS);
        assertEquals(3, indices.size());
        assertEquals(0, indices.get(0));
        assertEquals(1, indices.get(1));
        assertEquals(2, indices.get(2));
    }
    
    @Test
    void testGetIntParamDefault() {
        String command = "CREATE";
        GameCommand cmd = GameCommand.parse(command);
        
        assertEquals(10, cmd.getIntParam(Constants.PARAM_ANTE, 10));
        assertNull(cmd.getIntParam(Constants.PARAM_ANTE));
    }
}

