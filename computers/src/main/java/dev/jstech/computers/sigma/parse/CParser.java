/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.parse;

import dev.jstech.computers.sigma.DiagnosticBag;
import dev.jstech.computers.sigma.SigmaError;
import dev.jstech.computers.sigma.ast.CompilationUnit;
import dev.jstech.computers.sigma.ast.IDecl;
import dev.jstech.computers.sigma.ast.IExpr;
import dev.jstech.computers.sigma.ast.IStmt;
import dev.jstech.computers.sigma.ast.Operator;
import dev.jstech.computers.sigma.ast.TypeRef;
import dev.jstech.computers.sigma.lex.Token;
import dev.jstech.computers.sigma.lex.TokenKind;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads a file of the new Σ, written as C (computers/docs/SIGMA.md): libraries brought in with {@code use}, structs,
 * enums and typedefs, globals, and functions, {@code main} the one a program starts at and {@code on_init},
 * {@code on_tick} and {@code on_stop} the ones a program that stays up is called at.
 *
 * <p>It reads them into the tree the rest of the compiler knows. The file's functions and globals are the static
 * methods and fields of a class of its own, {@code static} ones private to it as C keeps them to their file; a name
 * one file declares and another uses is found across them, which is what linking does. Structs, and the kinds of
 * function a typedef names, are types of the program's, seen from every one of its files.
 *
 * <p>What Σ# has and C does not is refused where it is written, with what to write instead: a class, a string, new,
 * using, a lambda, foreach, try. A file written in the old Σ, with classes, is told to become Σ#.
 */
public final class CParser {

    private final TokenCursor cursor;
    private final DiagnosticBag diagnostics;
    private final TypeParser types;
    private final ExpressionParser expressions;
    private final StatementParser statements;
    /** The names the file's typedefs gave, shared with the type reader, which reads them as their types. */
    private final Map<String, TypeRef> aliases = new LinkedHashMap<>();
    /** The names the file's typedefs gave to kinds of function, whose arrays hold values rather than memory. */
    private final Set<String> functionTypes = new HashSet<>();
    private final List<CompilationUnit.Using> usings = new ArrayList<>();
    private final List<IDecl.ITypeDecl> declaredTypes = new ArrayList<>();
    private final List<IDecl.IMemberDecl> members = new ArrayList<>();
    /** Whether the file has a function a program that stays up is called at, which makes it stand on Script. */
    private boolean script;
    /** Whether the file has a function the machine calls on a kernel, which makes it stand on the kernel's base. */
    private boolean kernel;
    /** The name of the file's main, where it has one. */
    private Token main;

    /** What the class a file's functions and globals are gathered in is called before the file's own name. */
    public static final String FILE_CLASS_PREFIX = "__sg_";
    /** The namespace every type of a program in the new Σ is in, so each of its files sees the others'. */
    public static final String PROGRAM_NAMESPACE = "Program";
    /** What a global array's value is worked out by, before its name: a function the reader writes. */
    public static final String INIT_PREFIX = "__sg_init_";
    /** The library call that copies a text into an array of characters in memory, with the zero after it. */
    public static final String COPY_TEXT = "__sg_copy_text";
    /** The libraries use brings in, by the word written after it. */
    private static final Map<String, String> LIBRARIES = Map.of(
            "standard", "Standard",
            "kernel", "Kernel",
            "create", "External.Create",
            "ae2", "External.AE2",
            "refined", "External.RefinedStorage",
            "cc", "External.ComputerCraft");
    /** The functions a program that stays up is called at, and the methods of Script they answer. */
    private static final Map<String, String> HOOKS = Map.of(
            "on_init", "OnInit",
            "on_tick", "OnTick",
            "on_stop", "OnDestroy");
    /**
     * The functions the machine calls on a kernel, which its kernel library writes, and the methods of the kernel's
     * base they answer: its start, each slice's end, a key at the port, and a program's system call.
     */
    private static final Map<String, String> KERNEL_HOOKS = Map.of(
            "on_boot", "OnBoot",
            "on_slice", "OnSlice",
            "on_key", "OnKey",
            "on_syscall", "OnSyscall");
    private static final String MAIN = "main";
    private static final String KERNEL_BASE = "Kernel.KernelBase";
    private static final String TYPEDEF = "typedef";
    private static final String USE = "use";
    private static final String STACKALLOC = "stackalloc";
    /** The types a file's const may be of, each a value the compiler knows and puts where it is read. */
    private static final Set<String> CONSTANTS = Set.of("int", "long", "float", "double", "bool", "char", "byte");
    /**
     * The words of Σ# that are names like any other in C: "int out = in;" is a line C programs have, and "lock(&m);"
     * a call of a function of the program's own.
     */
    private static final Set<TokenKind> FREE_IN_C = EnumSet.of(TokenKind.RECORD, TokenKind.EVENT, TokenKind.THIS,
            TokenKind.BASE, TokenKind.VIRTUAL, TokenKind.OVERRIDE, TokenKind.ABSTRACT, TokenKind.PUBLIC,
            TokenKind.PRIVATE, TokenKind.PROTECTED, TokenKind.INTERNAL, TokenKind.READONLY, TokenKind.IN,
            TokenKind.OUT, TokenKind.IS, TokenKind.AS, TokenKind.LOCK, TokenKind.DISPOSE);
    /** What Σ# has and Σ does not, refused where it is written, each with what to write instead. */
    private static final Map<TokenKind, TextKey> NOT_IN_C = new LinkedHashMap<>();

    static {
        NOT_IN_C.put(TokenKind.CLASS, CTexts.NO_CLASSES);
        NOT_IN_C.put(TokenKind.INTERFACE, CTexts.NO_CLASSES);
        NOT_IN_C.put(TokenKind.STRING, CTexts.NO_STRINGS);
        NOT_IN_C.put(TokenKind.INTERPOLATED_STRING, CTexts.NO_STRINGS);
        NOT_IN_C.put(TokenKind.NEW, CTexts.NO_NEW);
        NOT_IN_C.put(TokenKind.USING, CTexts.NO_USING);
        NOT_IN_C.put(TokenKind.NAMESPACE, CTexts.NO_USING);
        NOT_IN_C.put(TokenKind.ARROW, CTexts.NO_LAMBDAS);
        NOT_IN_C.put(TokenKind.DELEGATE, CTexts.NO_LAMBDAS);
        NOT_IN_C.put(TokenKind.FOREACH, CTexts.NO_FOREACH);
        NOT_IN_C.put(TokenKind.TRY, CTexts.NO_EXCEPTIONS);
        NOT_IN_C.put(TokenKind.THROW, CTexts.NO_EXCEPTIONS);
    }

    public CParser(final List<Token> tokens, final DiagnosticBag diagnostics) {
        this.cursor = new TokenCursor(asC(tokens), diagnostics, 0);
        this.diagnostics = diagnostics;
        this.types = new TypeParser(this.cursor, diagnostics);
        this.expressions = new ExpressionParser(this.cursor, diagnostics, this.types);
        this.statements = this.expressions.statements();
        this.types.readC(this.aliases);
        this.statements.readC(this.functionTypes);
    }

    /** The class a file's functions and globals are gathered in, named after the file. */
    public static String fileClassOf(final String file) {
        final String leaf = file.replace('\\', '/');
        final int dot = leaf.lastIndexOf('.');
        final String stem = dot > leaf.lastIndexOf('/') ? leaf.substring(0, dot) : leaf;
        final StringBuilder out = new StringBuilder(FILE_CLASS_PREFIX);
        for (final char c : stem.toCharArray()) {
            // Every other mark by its number, so net-util.sg and net_util.sg are two classes; a folder's is two lines.
            if (Character.isLetterOrDigit(c) || c == '_') {
                out.append(c);
            } else {
                out.append(c == '/' ? "__" : "_" + Integer.toHexString(c) + "_");
            }
        }
        return out.toString();
    }

    /** The word that brings {@code namespace} into a file ({@code use standard;}), or null when none does. */
    public static String useWordOf(final String namespace) {
        for (final Map.Entry<String, String> library : LIBRARIES.entrySet()) {
            if (library.getValue().equals(namespace)) {
                return library.getKey();
            }
        }
        return null;
    }

    /** Whether a class is one a file of the new Σ gathered its functions and globals in. */
    public static boolean isFileClass(final String name) {
        return name.startsWith(FILE_CLASS_PREFIX);
    }

    /** Reads the whole file into the tree the compiler knows; what cannot be read is reported and passed over. */
    public CompilationUnit parse(final String file) {
        if (this.oldSigma()) {
            return new CompilationUnit(file, List.of(), List.of());
        }
        this.refuseWhatIsNotC();
        while (!this.cursor.atEnd()) {
            final int before = this.cursor.at();
            this.topLevel();
            if (this.cursor.at() == before) {
                this.cursor.advance();
            }
        }
        if (this.main != null && (this.script || this.kernel)) {
            // One that stays up is called at on_tick, so its main would never run: it is said, not passed over.
            this.diagnostics.error(this.main.line(), this.main.column(), SigmaError.C_ENTRY_POINT, 2);
        }
        final List<CompilationUnit.Declared> declared = new ArrayList<>();
        for (final IDecl.ITypeDecl type : this.declaredTypes) {
            declared.add(new CompilationUnit.Declared(PROGRAM_NAMESPACE, type));
        }
        final List<TypeRef> bases = this.kernel ? List.of(TypeRef.named(KERNEL_BASE, 1, 1))
                : this.script ? List.of(TypeRef.named("Standard.Script", 1, 1)) : List.of();
        declared.add(new CompilationUnit.Declared(PROGRAM_NAMESPACE, new IDecl.ClassDecl(
                EnumSet.of(IDecl.Modifier.PUBLIC), fileClassOf(file), bases, this.members,
                IDecl.ClassDecl.Flavour.CLASS, 1, 1)));
        return new CompilationUnit(file, this.usings, declared);
    }

    /*
     * The file with the words that mean something to Σ# and nothing to C read as names, which a program may call
     * anything it likes by. Only "dispose thing;" stays what it is, the one way to free an object the library gave.
     */
    private static List<Token> asC(final List<Token> tokens) {
        final List<Token> out = new ArrayList<>(tokens.size());
        for (int i = 0; i < tokens.size(); i++) {
            final Token token = tokens.get(i);
            final boolean frees = token.is(TokenKind.DISPOSE) && i + 1 < tokens.size()
                    && tokens.get(i + 1).is(TokenKind.IDENTIFIER);
            out.add(FREE_IN_C.contains(token.kind()) && !frees
                    ? Token.of(TokenKind.IDENTIFIER, token.text(), token.line(), token.column()) : token);
        }
        return out;
    }

    /* A file that opens as the old Σ did, with using, a namespace or a class: told once to become Σ#. */
    private boolean oldSigma() {
        final TokenKind first = this.cursor.peek().kind();
        if (first == TokenKind.USING || first == TokenKind.NAMESPACE || first == TokenKind.CLASS) {
            final Token at = this.cursor.peek();
            this.diagnostics.error(at.line(), at.column(), SigmaError.OLD_SIGMA);
            return true;
        }
        return false;
    }

    /* Every word of Σ# that Σ does not have, refused where it stands, before anything reads past it. */
    private void refuseWhatIsNotC() {
        for (int at = 0; this.cursor.kindAt(at) != TokenKind.END_OF_FILE; at++) {
            final TextKey instead = this.cursor.kindAt(at) == TokenKind.IDENTIFIER
                    && STACKALLOC.equals(this.cursor.tokenAt(at).text()) ? CTexts.NO_STACKALLOC
                    : NOT_IN_C.get(this.cursor.kindAt(at));
            if (instead != null) {
                final Token word = this.cursor.tokenAt(at);
                this.diagnostics.error(word.line(), word.column(), SigmaError.NOT_IN_C, word.text(), instead.text());
            }
        }
    }

    private void topLevel() {
        final Token start = this.cursor.peek();
        if (start.is(TokenKind.IDENTIFIER) && USE.equals(start.text())
                && this.cursor.kindAhead(1) == TokenKind.IDENTIFIER) {
            this.use();
            return;
        }
        if (start.is(TokenKind.IDENTIFIER) && TYPEDEF.equals(start.text())) {
            this.typedef();
            return;
        }
        if (start.is(TokenKind.STRUCT) && this.cursor.kindAhead(1) == TokenKind.IDENTIFIER
                && this.cursor.kindAhead(2) == TokenKind.LEFT_BRACE) {
            this.cursor.advance();
            final Token name = this.cursor.advance();
            this.declaredTypes.add(this.structBody(name.text(), name));
            this.cursor.expect(TokenKind.SEMICOLON);
            return;
        }
        if (start.is(TokenKind.ENUM) && (this.cursor.kindAhead(1) == TokenKind.LEFT_BRACE
                || this.cursor.kindAhead(1) == TokenKind.IDENTIFIER
                && this.cursor.kindAhead(2) == TokenKind.LEFT_BRACE)) {
            this.enumeration();
            return;
        }
        if (start.is(TokenKind.SEMICOLON)) {
            this.cursor.advance();
            return;
        }
        this.declaration();
    }

    /* "use standard;": a library, by the word for it. */
    private void use() {
        final Token start = this.cursor.advance();
        final Token word = this.cursor.advance();
        final String library = LIBRARIES.get(word.text());
        if (library == null) {
            this.diagnostics.error(word.line(), word.column(), SigmaError.NOT_A_LIBRARY, word.text());
        } else {
            this.usings.add(new CompilationUnit.Using(library, true, start.line(), start.column()));
        }
        this.cursor.expect(TokenKind.SEMICOLON);
    }

    /*
     * "typedef int (*syscall_fn)(int a, int b, int c);" names a kind of function; "typedef struct stock { ... }
     * stock;" a struct; "typedef int pid_t;" another name for a type.
     */
    private void typedef() {
        this.cursor.advance();
        if (this.cursor.check(TokenKind.STRUCT) && (this.cursor.kindAhead(1) == TokenKind.LEFT_BRACE
                || this.cursor.kindAhead(1) == TokenKind.IDENTIFIER
                && this.cursor.kindAhead(2) == TokenKind.LEFT_BRACE)) {
            this.cursor.advance();
            final Token tag = this.cursor.check(TokenKind.IDENTIFIER) ? this.cursor.advance() : null;
            final int bodyAt = this.cursor.at();
            final Token open = this.cursor.peek();
            // The struct is called by the name after its braces when it has none before them.
            final String afterName = this.nameAfterBraces(bodyAt);
            final String name = tag != null ? tag.text() : afterName;
            if (name == null) {
                this.diagnostics.error(open.line(), open.column(), SigmaError.EXPECTED_TOKEN,
                        TokenKind.IDENTIFIER.describe(), open.describe());
                return;
            }
            this.declaredTypes.add(this.structBody(name, tag != null ? tag : open));
            final Token alias = this.cursor.peek();
            final String aliasName = this.cursor.expectIdentifier();
            if (!aliasName.isEmpty() && !aliasName.equals(name)) {
                this.aliases.put(aliasName, TypeRef.named(name, alias.line(), alias.column()));
            }
            this.cursor.expect(TokenKind.SEMICOLON);
            return;
        }
        final TypeRef type = this.types.parseReturnType();
        if (type == null) {
            return;
        }
        if (this.cursor.check(TokenKind.LEFT_PAREN) && this.cursor.kindAhead(1) == TokenKind.STAR) {
            this.cursor.advance();
            this.cursor.advance();
            final Token name = this.cursor.peek();
            final String named = this.cursor.expectIdentifier();
            this.cursor.expect(TokenKind.RIGHT_PAREN);
            final List<IDecl.Parameter> parameters = this.parameters();
            this.cursor.expect(TokenKind.SEMICOLON);
            this.functionTypes.add(named);
            this.declaredTypes.add(new IDecl.DelegateDecl(EnumSet.of(IDecl.Modifier.PUBLIC), type, named, parameters,
                    name.line(), name.column()));
            return;
        }
        final Token name = this.cursor.peek();
        final String named = this.cursor.expectIdentifier();
        this.cursor.expect(TokenKind.SEMICOLON);
        if (!named.isEmpty()) {
            this.aliases.put(named, new TypeRef(type.name(), type.arguments(), type.arrayRank(), type.names(),
                    name.line(), name.column()));
        }
    }

    /* The name after a struct's braces that start at {@code from}, without reading: null when there is none. */
    private String nameAfterBraces(final int from) {
        int depth = 0;
        for (int at = from; this.cursor.kindAt(at) != TokenKind.END_OF_FILE; at++) {
            final TokenKind kind = this.cursor.kindAt(at);
            if (kind == TokenKind.LEFT_BRACE) {
                depth++;
            } else if (kind == TokenKind.RIGHT_BRACE && --depth == 0) {
                return this.cursor.kindAt(at + 1) == TokenKind.IDENTIFIER ? this.cursor.tokenAt(at + 1).text() : null;
            }
        }
        return null;
    }

    /* "{ char name[32]; int amount; }": a struct's fields, an array among them lying inside it. */
    private IDecl.ClassDecl structBody(final String name, final Token at) {
        final List<IDecl.IMemberDecl> fields = new ArrayList<>();
        this.cursor.expect(TokenKind.LEFT_BRACE);
        while (!this.cursor.check(TokenKind.RIGHT_BRACE) && !this.cursor.atEnd()) {
            final int before = this.cursor.at();
            final TypeRef base = this.types.parseTypeRef();
            if (base == null) {
                this.cursor.advance();
                continue;
            }
            do {
                final TypeRef type = this.types.pastStars(base);
                final Token field = this.cursor.peek();
                final String named = this.cursor.expectIdentifier();
                if (this.cursor.match(TokenKind.LEFT_BRACKET)) {
                    final IExpr length = this.expressions.parseExpression();
                    this.cursor.expect(TokenKind.RIGHT_BRACKET);
                    fields.add(new IDecl.FieldDecl(EnumSet.of(IDecl.Modifier.PUBLIC, IDecl.Modifier.FIXED), type,
                            named, length, field.line(), field.column()));
                } else {
                    fields.add(new IDecl.FieldDecl(EnumSet.of(IDecl.Modifier.PUBLIC), type, named, null,
                            field.line(), field.column()));
                }
            } while (this.cursor.match(TokenKind.COMMA));
            this.cursor.expect(TokenKind.SEMICOLON);
            if (this.cursor.at() == before) {
                this.cursor.advance();
            }
        }
        this.cursor.expect(TokenKind.RIGHT_BRACE);
        return new IDecl.ClassDecl(EnumSet.of(IDecl.Modifier.PUBLIC), name, List.of(), fields,
                IDecl.ClassDecl.Flavour.STRUCT, at.line(), at.column());
    }

    /*
     * "enum state { READY, WAITING, ENDED };": C's enum values are numbers every file sees, so each is a constant of
     * the file's, one more than the one before unless it says otherwise; the enum's name is a number's type.
     */
    private void enumeration() {
        this.cursor.advance();
        if (this.cursor.check(TokenKind.IDENTIFIER)) {
            final Token name = this.cursor.advance();
            this.aliases.put(name.text(), TypeRef.named("int", name.line(), name.column()));
        }
        this.cursor.expect(TokenKind.LEFT_BRACE);
        IExpr previous = null;
        while (!this.cursor.check(TokenKind.RIGHT_BRACE) && !this.cursor.atEnd()) {
            final int before = this.cursor.at();
            final Token constant = this.cursor.peek();
            final String named = this.cursor.expectIdentifier();
            IExpr value;
            if (this.cursor.match(TokenKind.ASSIGN)) {
                value = this.expressions.parseExpression();
            } else if (previous == null) {
                value = new IExpr.Literal(TokenKind.INT_LITERAL, 0, constant.line(), constant.column());
            } else {
                value = new IExpr.Binary(Operator.ADD, previous,
                        new IExpr.Literal(TokenKind.INT_LITERAL, 1, constant.line(), constant.column()),
                        constant.line(), constant.column());
            }
            previous = new IExpr.Name(named, constant.line(), constant.column());
            this.members.add(new IDecl.FieldDecl(EnumSet.of(IDecl.Modifier.PUBLIC, IDecl.Modifier.CONST),
                    TypeRef.named("int", constant.line(), constant.column()), named, value, constant.line(),
                    constant.column()));
            if (!this.cursor.match(TokenKind.COMMA) || this.cursor.at() == before) {
                break;
            }
        }
        this.cursor.expect(TokenKind.RIGHT_BRACE);
        this.cursor.expect(TokenKind.SEMICOLON);
    }

    /* A function, written or only declared, or the file's globals: what C writes everywhere else at the top. */
    private void declaration() {
        final Token start = this.cursor.peek();
        final boolean local = this.cursor.check(TokenKind.STATIC);
        if (local) {
            this.cursor.advance();
        }
        final boolean constant = this.cursor.check(TokenKind.CONST);
        if (!this.types.isTypeStart(this.cursor.peek().kind()) && !this.cursor.check(TokenKind.VOID)) {
            final Token at = this.cursor.peek();
            this.diagnostics.error(at.line(), at.column(), SigmaError.EXPECTED_DECLARATION, at.describe());
            this.skipPast();
            return;
        }
        final TypeRef type = this.types.parseReturnType();
        if (type == null) {
            this.skipPast();
            return;
        }
        final Token name = this.cursor.peek();
        if (this.cursor.check(TokenKind.IDENTIFIER) && this.cursor.kindAhead(1) == TokenKind.LEFT_PAREN) {
            this.cursor.advance();
            this.function(local, type, name);
            return;
        }
        this.globals(local, constant, type, start);
    }

    /* "int count(struct stock *list, int n) { ... }", or the same with a semicolon, which declares it only. */
    private void function(final boolean local, final TypeRef returned, final Token name) {
        final List<IDecl.Parameter> parameters = this.parameters();
        if (this.cursor.match(TokenKind.SEMICOLON)) {
            return;
        }
        final IStmt.Block body = this.statements.parseBlock();
        final String kernelHook = KERNEL_HOOKS.get(name.text());
        final String hook = kernelHook != null ? kernelHook : HOOKS.get(name.text());
        if (hook != null) {
            this.kernel |= kernelHook != null;
            this.script |= kernelHook == null;
            this.members.add(new IDecl.MethodDecl(EnumSet.of(IDecl.Modifier.PUBLIC, IDecl.Modifier.OVERRIDE),
                    returned, hook, parameters, body, name.line(), name.column()));
            return;
        }
        final Set<IDecl.Modifier> modifiers = EnumSet.of(local ? IDecl.Modifier.PRIVATE : IDecl.Modifier.PUBLIC,
                IDecl.Modifier.STATIC);
        if (MAIN.equals(name.text())) {
            this.main = name;
        }
        final String named = MAIN.equals(name.text()) ? "Main" : name.text();
        this.members.add(new IDecl.MethodDecl(modifiers, returned, named, parameters, body, name.line(),
                name.column()));
    }

    /* "(int a, char name[], struct task *t)", or "(void)" for none; an array parameter is a pointer, as in C. */
    private List<IDecl.Parameter> parameters() {
        final List<IDecl.Parameter> out = new ArrayList<>();
        this.cursor.expect(TokenKind.LEFT_PAREN);
        if (this.cursor.check(TokenKind.VOID) && this.cursor.kindAhead(1) == TokenKind.RIGHT_PAREN) {
            this.cursor.advance();
        }
        while (!this.cursor.check(TokenKind.RIGHT_PAREN) && !this.cursor.atEnd()) {
            final int before = this.cursor.at();
            final Token start = this.cursor.peek();
            TypeRef type = this.types.parseTypeRef();
            if (type == null) {
                break;
            }
            String named = "p" + out.size();
            if (this.cursor.check(TokenKind.IDENTIFIER)) {
                named = this.cursor.advance().text();
            }
            if (this.cursor.match(TokenKind.LEFT_BRACKET)) {
                if (!this.cursor.check(TokenKind.RIGHT_BRACKET)) {
                    this.expressions.parseExpression();
                }
                this.cursor.expect(TokenKind.RIGHT_BRACKET);
                type = this.functionTypes.contains(type.name()) ? type.withArrayRank(1)
                        : TypeRef.pointer(type, 0, start.line(), start.column());
            }
            out.add(new IDecl.Parameter(false, type, named, start.line(), start.column()));
            if (!this.cursor.match(TokenKind.COMMA) || this.cursor.at() == before) {
                break;
            }
        }
        this.cursor.expect(TokenKind.RIGHT_PAREN);
        return out;
    }

    /*
     * "static struct task tasks[64];", "static int current = 0;": the file's own globals. An array of values lies in
     * memory the program holds from its start, which the name points at; an array of functions holds values. What
     * an array is given is written into it by a function made for it, which its field's value calls.
     */
    private void globals(final boolean local, final boolean constant, final TypeRef base, final Token start) {
        do {
            final TypeRef type = this.types.pastStars(base);
            final Token at = this.cursor.peek();
            final String name = this.cursor.expectIdentifier();
            if (name.isEmpty()) {
                this.skipPast();
                return;
            }
            final CDeclarator declared = this.statements.cDeclarator(type, name, at, constant);
            final Set<IDecl.Modifier> modifiers = EnumSet.of(local ? IDecl.Modifier.PRIVATE : IDecl.Modifier.PUBLIC,
                    IDecl.Modifier.STATIC);
            if (!declared.array()) {
                if (declared.items() != null) {
                    // Refused as a local's braces are, rather than passed over with the global left at zero.
                    this.diagnostics.error(at.line(), at.column(), SigmaError.NOT_IN_THE_SUBSET,
                            CTexts.BRACES_FOR_A_VALUE.text(), CTexts.FIELD_BY_FIELD.text());
                }
                if (constant && declared.value() != null && CONSTANTS.contains(type.name()) && type.equals(base)) {
                    // The const of "const char *name" is what it points at's; that of "const int most" is its own.
                    modifiers.remove(IDecl.Modifier.STATIC);
                    modifiers.add(IDecl.Modifier.CONST);
                }
                this.members.add(new IDecl.FieldDecl(modifiers, type, name, declared.value(), at.line(),
                        at.column()));
                continue;
            }
            final List<IStmt> made = new ArrayList<>(this.statements.cStatements(declared));
            if (made.isEmpty() || !(made.getFirst() instanceof IStmt.LocalDecl room)) {
                continue;
            }
            final boolean values = this.functionTypes.contains(type.name());
            final TypeRef held = room.type();
            // A global in memory is the program's from its start to its end, not the call's: calloc, not stackalloc.
            if (!values) {
                made.set(0, new IStmt.LocalDecl(held, name, new IExpr.Cast(held, new IExpr.Call(
                        new IExpr.Name("calloc", at.line(), at.column()), List.of(declared.lengthOrCounted(),
                        new IExpr.SizeOf(type, at.line(), at.column())), at.line(), at.column()), at.line(),
                        at.column()), false, at.line(), at.column()));
            }
            made.add(new IStmt.Return(new IExpr.Name(name, at.line(), at.column()), at.line(), at.column()));
            final String init = INIT_PREFIX + name;
            this.members.add(new IDecl.MethodDecl(EnumSet.of(IDecl.Modifier.PRIVATE, IDecl.Modifier.STATIC), held,
                    init, List.of(), new IStmt.Block(made, at.line(), at.column()), at.line(), at.column()));
            this.members.add(new IDecl.FieldDecl(modifiers, held, name, new IExpr.Call(
                    new IExpr.Name(init, at.line(), at.column()), List.of(), at.line(), at.column()), at.line(),
                    at.column()));
        } while (this.cursor.match(TokenKind.COMMA));
        this.cursor.expect(TokenKind.SEMICOLON);
    }

    /* Past what could not be read, to the end of its statement or block, so one mistake is reported once. */
    private void skipPast() {
        int depth = 0;
        while (!this.cursor.atEnd()) {
            final Token token = this.cursor.advance();
            if (token.is(TokenKind.LEFT_BRACE)) {
                depth++;
            } else if (token.is(TokenKind.RIGHT_BRACE) && --depth <= 0) {
                return;
            } else if (token.is(TokenKind.SEMICOLON) && depth == 0) {
                return;
            }
        }
    }
}
