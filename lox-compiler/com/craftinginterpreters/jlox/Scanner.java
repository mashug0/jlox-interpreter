package com.craftinginterpreters.jlox;


import static com.craftinginterpreters.jlox.TokenType.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Scanner {

    private final String source;
    private final List<Token> tokens = new ArrayList<>();

    private static final Map<String , TokenType> Keywords;

    static{
        Keywords = new HashMap<>();

        Keywords.put("or", OR);
        Keywords.put("and" , AND);
        Keywords.put("class" ,CLASS);
        Keywords.put("else", ELSE);
        Keywords.put("true", TRUE);
        Keywords.put("false" , FALSE);
        Keywords.put("if", IF);
        Keywords.put("while", WHILE);
        Keywords.put("for", FOR);
        Keywords.put("nil" , NIL);
        Keywords.put("print", PRINT);
        Keywords.put("return", RETURN);
        Keywords.put("super", SUPER);
        Keywords.put("this", THIS);
        Keywords.put("var", VAR);
        Keywords.put("fun", FUNCTION);
    }
    
    private int start = 0;
    private int current = 0;
    private int line = 1;

    public Scanner(String source) {
        this.source = source;
    }
    private boolean isAtEnd(){
        return current >= source.length();
    }

    private char advance(){
        return source.charAt(current++);
    }

    private void addToken(TokenType type){
        addToken( type , null);
    }
    private void addToken(TokenType type , Object literal){
        String text = source.substring(start , current);
        tokens.add(new Token(type, text, literal, line));
    }

    List<Token> scanTokens(){
        while (!isAtEnd()) {
            start = current;
            scanToken();
        }

        tokens.add(new Token(EOF, "", null, line));
        return tokens;
    }

    private void scanToken(){
        char c = advance();
        switch (c) {

            case '(': addToken(LEFT_PAREN);break;
            case ')': addToken(RIGHT_PAREN);break;
            case '{': addToken(LEFT_BRACE);break;
            case '}': addToken(RIGHT_BRACE);break;
            case ',': addToken(COMMA);break;
            case ';': addToken(SEMI_COLON);break;
            case '-': addToken(MINUS);break;
            case '+': addToken(PLUS);break;
            case '*': addToken(STAR);break;
            case '.': addToken(DOT);break;
            case '!':
                addToken(match('=') ? BANG_EQUAL:BANG);
                break;
            case '=':
                addToken(match('=') ? EQUAL_EQUAL: EQUAL);
                break;
            case '<':
                addToken(match('=') ? LESS_EQUAL:LESS);
                break;
            case '>':
                addToken(match('=') ? GREATER_EQUAL: GREATER);
                break;

            case '/':
                if (match('/')) {
                    while (peek() != '\n' && !isAtEnd()) advance();
                } 
                else if(match('*')){
                    while ( (peek() != '*' || peekNext() != '/') && !isAtEnd()) {
                        advance();
                    }
                    advance();
                    advance();
                }
                else{
                    addToken(SLASH);
                }
                break;

            case ' ':break;
            case '\r':break;
            case '\t':break;
            case '\n': line++; break;
            
            case '"' : string();break;

            
            

            default:
                if (isDigit(c)) {
                    number();
                }else if (isAlpha(c)) {
                    identifier();
                }else{
                    Lox.error(line, "Unexpected character.");
                }
                break;

        }

    }

    private void identifier(){
        while (isAlphameric(peek())) advance();
        String text = source.substring(start,current);
        TokenType type = Keywords.get(text);
        if (type == null) {
            type = IDENTIFIER;
        } 
        addToken(type);
    }

    
    private void number(){
        while (isDigit(peek())) advance();

        if (peek() == '.' && isDigit(peekNext())) {
            advance();

            while (isDigit(peek())) advance();
        }

        addToken(NUMBER , Double.parseDouble(source.substring(start, current)));
    }

    private void string(){
        while (peek() != '"' & !isAtEnd()) {
            if (peek() != '\n') line++;
            advance();
        }

        if (isAtEnd()) {
            Lox.error(line, "Undetermined string");
            return;
        }

        advance();

        String value = source.substring(start+1 , current-1);
        addToken(STRING, value);

    }
    private boolean match(char expected){
        if (isAtEnd()) return false;
        if (source.charAt(current) != expected) return false;

        current++;
        return true;
    }

    private char peek(){
        if(isAtEnd()) return '\0';
        return source.charAt(current);
    }

    private char peekNext(){
        if (current+1 >= source.length()) return '\0';
        return source.charAt(current+1);
    }

    private boolean isAlpha(char c){
        return (c >= 'a' && c <= 'z') ||
               (c >= 'A' && c <= 'Z') ||
               c == '_';

    }

    private boolean isAlphameric(char c){
        return isAlpha(c) || isDigit(c);
    }
    private boolean isDigit(char c){
        return c >= '0' && c <= '9';
    }
}
