package com.craftinginterpreters.jlox;

enum TokenType {
    // Single-character Token
    LEFT_PAREN, RIGHT_PAREN , LEFT_BRACE , RIGHT_BRACE,
    COMMA, DOT , SEMI_COLON, MINUS, PLUS, SLASH, STAR,

    //One or Two Character Token
    BANG, BANG_EQUAL,
    EQUAL, EQUAL_EQUAL,
    GREATER, GREATER_EQUAL,
    LESS, LESS_EQUAL,

    //Literals
    IDENTIFIER, STRING, NUMBER,

    //Keywords
    AND, CLASS, ELSE, FALSE, IF, WHILE, FOR,
    NIL, OR, PRINT, RETURN, SUPER, THIS, TRUE,
    VAR, FUNCTION, 
    
    EOF

}
