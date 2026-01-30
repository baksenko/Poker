package com.poker.common;

import com.poker.common.ProtocolHelper.Command;
import com.poker.common.ProtocolHelper.ProtocolMessage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

class ProtocolHelperTest {
    
    @Test
    void testParseCommand() {
        String command = "CREATE ANTE=10 BET=20";
        Command cmd = ProtocolHelper.parseCommand(command);
        
        assertEquals("CREATE", cmd.getAction());
        assertEquals("10", cmd.getParam("ANTE"));
        assertEquals("20", cmd.getParam("BET"));
    }
    
    @Test
    void testParseMessage() {
        String message = "GAME1 P1 JOIN GAME=GAME1 NAME=Alice";
        ProtocolMessage msg = ProtocolHelper.parseMessage(message);
        
        assertEquals("GAME1", msg.getGameId());
        assertEquals("P1", msg.getPlayerId());
        assertEquals("JOIN", msg.getAction());
        assertEquals("GAME1", msg.getParam("GAME"));
        assertEquals("Alice", msg.getParam("NAME"));
    }
    
    @Test
    void testBuildEvent() {
        Map<String, String> params = Map.of(
            "PLAYER", "P1",
            "CARDS", "ACE_SPADES,KING_HEARTS"
        );
        
        String event = ProtocolHelper.buildEvent("DEAL", params);
        assertTrue(event.contains("DEAL"));
        assertTrue(event.contains("PLAYER=P1"));
    }
    
    @Test
    void testParseList() {
        List<String> list = ProtocolHelper.parseList("a,b,c");
        assertEquals(3, list.size());
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
        assertEquals("c", list.get(2));
    }
    
    @Test
    void testBuildList() {
        List<String> list = List.of("a", "b", "c");
        String result = ProtocolHelper.buildList(list);
        assertEquals("a,b,c", result);
    }
    
    @Test
    void testToFromBytes() {
        String original = "Hello, World!";
        byte[] bytes = ProtocolHelper.toBytes(original);
        String decoded = ProtocolHelper.fromBytes(bytes);
        assertEquals(original, decoded);
    }
}

