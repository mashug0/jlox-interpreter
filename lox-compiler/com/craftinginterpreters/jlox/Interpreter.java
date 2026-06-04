package com.craftinginterpreters.jlox;

import java.util.ArrayList;
import java.util.List;

import com.craftinginterpreters.jlox.Expr.Binary;
import com.craftinginterpreters.jlox.Expr.Call;
import com.craftinginterpreters.jlox.Expr.Grouping;
import com.craftinginterpreters.jlox.Expr.Literal;
import com.craftinginterpreters.jlox.Expr.Logical;
import com.craftinginterpreters.jlox.Expr.Unary;
import com.craftinginterpreters.jlox.Expr.Variable;
import com.craftinginterpreters.jlox.Expr.Assign;
import com.craftinginterpreters.jlox.Stmt.Expression;
import com.craftinginterpreters.jlox.Stmt.Print;
import com.craftinginterpreters.jlox.Stmt.Var;


public class Interpreter implements Expr.Visitor<Object>,
                                    Stmt.Visitor<Void>{


    private Enviorment enviorment = new Enviorment();
                                        

    public void interpret(List<Stmt> statements){
        try {
           for(Stmt statement : statements){
                execute(statement);
           } 
        } catch (RuntimeError error) {
            Lox.runTimeError(error);
        }
    }


    @Override
    public Void visitBlockStmt(Stmt.Block block){
        executeBlock(block.statements , new Enviorment(enviorment));
        return null;
    }

    @Override
    public Void visitExpressionStmt(Stmt.Expression stmt) {
       evaluate(stmt.expression);
       return null;
    }

    @Override
    public Void visitIfStmt(Stmt.If statment){
        Object condition = evaluate(statment.condition);

        if (isTruthy(condition)) {
            execute(statment.thenBranch);
        }else if (statment.elseBranch != null) {
            execute(statment.elseBranch);
        }
        
        return null;    
    }

    @Override
    public Void visitWhileStmt(Stmt.While statement){
        while (isTruthy(evaluate(statement.condition))) {
            execute(statement.body);
        }
        return null;
    }

    @Override
    public Void visitPrintStmt(Stmt.Print stmt) {
        Object value = evaluate(stmt.expression);
        System.out.println(stringify(value));
        return null;
    }

    @Override
    public Void visitVarStmt(Var stmt) {
        Object value = null;

        if (stmt.initializer != null) {
            value = evaluate(stmt.initializer);
        }

        enviorment.define(stmt.name.lexeme, value);

        return null;
    }


    @Override
    public Object visitAssignExpr(Assign assign){
        Object value = evaluate(assign.value);
        enviorment.assign(assign.name , value);
        return value;
    }

    @Override
    public Object visitBinaryExpr(Binary binary) {
        Object left = evaluate(binary.left);
        Object right = evaluate(binary.right);

        switch (binary.operator.type) {
            case MINUS:
                checkNumberOperands(binary.operator , right , left );
                return (double)left - (double)right;
            case PLUS:
                if (left instanceof Double && right instanceof Double) {
                    return (double)left + (double)right;
                }
                if (left instanceof String && right instanceof String) {
                    return (String)left + (String)right;
                }
                throw new RuntimeError(binary.operator,
                    "Operands must be two numbers or two strings.");

            case SLASH:
                checkNumberOperands(binary.operator , right , left );
                return (double) left / (double)right;
            case STAR:
                checkNumberOperands(binary.operator , right , left );
                return (double)left * (double)right;

            case GREATER:
                checkNumberOperands(binary.operator , right , left );
                return (double) left > (double) right;
            case GREATER_EQUAL:
                checkNumberOperands(binary.operator , right , left );
                return (double) left >= (double) right;
            case LESS:
                checkNumberOperands(binary.operator , right , left );
                return (double) left < (double) right;
            case LESS_EQUAL:
                checkNumberOperands(binary.operator , right , left );
                return (double)left <= (double)right; 
            case BANG: return !isEqual(left, right);
            case EQUAL_EQUAL: return isEqual(left, right);
        }   
        
        return null;

    }

    @Override
    public Object visitCallExpr(Call call){
        Object callee = evaluate(call.callee);
        List<Object> arguements = new ArrayList<>();

        for (Expr argument : call.arguments) {
            arguements.add(evaluate(argument));
        }

        LoxCollable function = (LoxCollable)callee;
        return function.call(this, arguements);
    }

    @Override
    public Object visitGroupingExpr(Grouping grouping) {
        return evaluate(grouping.expression);
    }

    @Override
    public Object visitLiteralExpr(Literal literal) {
        return literal.value;    
    }

    @Override
    public Object visitLogicalExpr(Logical logical){
        Object left = evaluate(logical.left);

        if (logical.operator.type == TokenType.OR) {
            if (isTruthy(left)) {
                return left;
            }
        }else{
            if (!isTruthy(left)) {
                return left;
            }
        }   

        return evaluate(logical.right);

    }

    @Override
    public Object visitUnaryExpr(Unary unary) {
        Object right = evaluate(unary.right);

        switch (unary.operator.type) {
            case MINUS:
                checkNumberOperand(unary.operator , right);
                return -(double)right;
            case BANG:
                return !isTruthy(right);
        }
        return null;
    }


    @Override
    public Object visitVariableExpr(Variable expr) {
        return enviorment.get(expr.name);
    }

    private void checkNumberOperand(Token operator, Object right) {
        if (right instanceof Double) return;
        throw new RuntimeError(operator , "Operand must be a number.");
    }

    private void checkNumberOperands(Token operator , Object right , Object left){
        
        if (right instanceof Double && left instanceof Double) return;
        throw new RuntimeError(operator, "Operands must be numbers.");

    }
    private boolean isEqual(Object left, Object right) {
        if (left == null && right == null) return true;
        if(left == null) return false;
        
        return left.equals(right); 
    }

    private String stringify(Object object){
        if(object == null) return "nil";

        if (object instanceof Double) {
            String text = object.toString();
            if (text.endsWith(".0")) {
                text = text.substring(0 , text.length() -2);
            }

            return text;
        }
        return object.toString();

    }

    private boolean isTruthy(Object object) {
        if (object == null) return false;
        if (object instanceof Boolean) return (boolean)object;
        return true;
    }

    private Object evaluate(Expr expr){
        return expr.accept(this);
    }

    private void execute(Stmt statement) {
        statement.accept(this);
    }

    private void executeBlock(List<Stmt> statements , Enviorment enviorment){
        Enviorment previous = this.enviorment;

        try{
            this.enviorment = enviorment;
            for (Stmt statement : statements) {
                execute(statement);
            }
        }finally{
            this.enviorment = previous;
        }
    }
    

}
