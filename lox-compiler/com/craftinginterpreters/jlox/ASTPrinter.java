package com.craftinginterpreters.jlox;

import com.craftinginterpreters.jlox.Expr.Assign;
import com.craftinginterpreters.jlox.Expr.Binary;
import com.craftinginterpreters.jlox.Expr.Call;
import com.craftinginterpreters.jlox.Expr.Grouping;
import com.craftinginterpreters.jlox.Expr.Literal;
import com.craftinginterpreters.jlox.Expr.Logical;
import com.craftinginterpreters.jlox.Expr.Unary;
import com.craftinginterpreters.jlox.Expr.Variable;

public class ASTPrinter implements Expr.Visitor<String> {

    String print(Expr expr){
        return expr.accept(this);
    }

    @Override
    public String visitBinaryExpr(Binary binary) {
        return paranthesize(binary.operator.lexeme , binary.left , binary.right);
        
    }

    @Override
    public String visitGroupingExpr(Grouping grouping) {
        
        return paranthesize("group" , grouping.expression);
    }

    @Override
    public String visitLiteralExpr(Literal literal) {
        if (literal.value == null) return "nil";
        return literal.value.toString();

    }

    @Override
    public String visitUnaryExpr(Unary unary) {
        return paranthesize(unary.operator.lexeme , unary.right);
    }

    private String paranthesize(String name, Expr ...exprs){
        StringBuilder builder = new StringBuilder();

        builder.append("(").append(name);

        for (Expr expr : exprs) {
            builder.append(" ");
            builder.append(expr.accept(this));
        }

        builder.append(")");

        return builder.toString();
    }

    public static void main(String[] args) {
        Expr expression = new Expr.Binary(
        new Expr.Unary(
            new Token(TokenType.MINUS, "-", null, 1),
            new Expr.Literal(123)),
            new Token(TokenType.STAR, "*", null, 1),
            new Expr.Grouping(
            new Expr.Literal(45.67)));

        System.out.println(new ASTPrinter().print(expression));
    }

    @Override
    public String visitVariableExpr(Variable expr) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitVariableExpr'");
    }

    @Override
    public String visitAssignExpr(Assign expr) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitAssignExpr'");
    }

    @Override
    public String visitLogicalExpr(Logical expr) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitLogicalExpr'");
    }

    @Override
    public String visitCallExpr(Call expr) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'visitCallExpr'");
    }

}
