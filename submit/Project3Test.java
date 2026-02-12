import java.util.StringTokenizer;
import itsc2214.*;

/**
 * Project 3 Setup.
 * ITSC 2214 Fall 2025
 * 
 * @author Lok Malhotra
 */
public class Project3 implements ExpressionEvaluator {

    /**
     * Checks whether an infix expression has balanced parentheses.
     * @param expr the infix expression to check
     * @return true if parentheses are balanced, false otherwise
     */
    @Override
    public boolean balancedParenthesis(String expr) {
        StackADT<String> parenStack = Factory.makeStackArrayList();
        StringTokenizer tokens = new StringTokenizer(expr, " +-*/()", true);
        
        while (tokens.hasMoreTokens()) {
            String currentToken = tokens.nextToken().trim();
            if (currentToken.isEmpty()) continue;
            
            if (currentToken.equals("(")) {
                parenStack.push(currentToken);
            } else if (currentToken.equals(")")) {
                if (parenStack.isEmpty()) {
                    return false;
                }
                parenStack.pop();
            }
        }
        
        return parenStack.isEmpty();
    }

    /**
     * Converts an infix expression to a postfix (RPN) expression.
     * @param expr the infix expression
     * @return a QueueADT containing the postfix tokens
     */
    @Override
    public QueueADT<String> infix2Postfix(String expr) {
        StackADT<String> operatorStack = Factory.makeStackArrayList();
        QueueADT<String> outputQueue = Factory.makeQueueArrayList();
        StringTokenizer tokens = new StringTokenizer(expr, " +-*/()", true);

        while (tokens.hasMoreTokens()) {
            String currentToken = tokens.nextToken().trim();
            if (currentToken.isEmpty())
                continue;

            // numbers
            if (currentToken.matches("\\d+")) {  
                outputQueue.enqueue(currentToken);
            } 
            // left parenthesis
            else if (currentToken.equals("(")) {
                operatorStack.push(currentToken);
            } 
            // right parenthesis
            else if (currentToken.equals(")")) {
                while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
                    outputQueue.enqueue(operatorStack.pop());
                }
                if (!operatorStack.isEmpty() && operatorStack.peek().equals("("))
                    operatorStack.pop();
            } 
            // operators
            else if (currentToken.matches("[+\\-*/]")) {
                while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
                    int currentPrecedence = getPrecedenceValue(currentToken);
                    int stackPrecedence = getPrecedenceValue(operatorStack.peek());
                    if (currentPrecedence <= stackPrecedence) {
                        outputQueue.enqueue(operatorStack.pop());
                    } else {
                        break;
                    }
                }
                operatorStack.push(currentToken);
            }
        }

        while (!operatorStack.isEmpty()) {
            outputQueue.enqueue(operatorStack.pop());
        }
        return outputQueue;
    }   

    /**
     * Returns the precedence value for an operator.
     * Only used internally to compare +, -, *, /
     * @return 1 if equals= or +
     * @param op to check +,-,*,/
     */
    private int getPrecedenceValue(String op) {
        if (op.equals("+") || op.equals("-")) return 1;
        if (op.equals("*") || op.equals("/")) return 2;
        return 0;
    }

    /**
     * Evaluates a postfix (RPN) expression.
     * @param postfix queue of tokens in postfix order
     * @return integer result of the expression
     * @throws ArithmeticException if division by zero occurs
     * @throws IllegalArgumentException if expression is invalid
     */
    @Override
    public int evaluatePostfix(QueueADT<String> postfix) 
            throws ArithmeticException, IllegalArgumentException {

        StackADT<Integer> valueStack = Factory.makeStackArrayList();

        while (!postfix.isEmpty()) {
            String currentToken = postfix.dequeue();

            if (currentToken.matches("\\d+")) { 
                valueStack.push(Integer.parseInt(currentToken));
            } else if (currentToken.matches("[+\\-*/]")) {
                if (valueStack.size() < 2) {
                    throw new IllegalArgumentException("Invalid postfix expression");
                }
                int right = valueStack.pop();
                int left = valueStack.pop();
                int result = 0;

                switch (currentToken) {
                    case "+": 
                        result = left + right;
                        break;
                    case "-":
                        result = left - right;
                        break;
                    case "*":
                        result = left * right;
                        break;
                    case "/":
                        if (right == 0) throw new ArithmeticException("Division by zero");
                        result = left / right;
                        break;
                }
                valueStack.push(result);
            } else {
                throw new IllegalArgumentException("Unexpected token: " + currentToken);
            }
        }

        if (valueStack.size() != 1) {
            throw new IllegalArgumentException("Invalid postfix expression");
        }
        return valueStack.pop();
    }

    /**
     * Evaluates an infix expression by converting it to postfix first.
     * @param expr infix expression
     * @return integer result
     */
    @Override
    public int evaluateInfix(String expr) 
            throws ArithmeticException, IllegalArgumentException {
        
        if (!balancedParenthesis(expr)) {
            throw new IllegalArgumentException("Unbalanced parentheses in expression");
        }
        QueueADT<String> postfixExpr = infix2Postfix(expr);
        return evaluatePostfix(postfixExpr);
    }
}