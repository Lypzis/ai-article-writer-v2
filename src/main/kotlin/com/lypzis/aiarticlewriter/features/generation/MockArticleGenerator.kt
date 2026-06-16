package com.lypzis.aiarticlewriter.features.generation

class MockArticleGenerator : ArticleGenerator {
    override suspend fun generateArticle() =
        ArticleParser.parse(mockArticleLines)
}

private val mockArticleLines = listOf(
    "Title: Mastering JavaScript: A Deep Dive into the World of Web Development",
    "",
    "Introduction:",
    "JavaScript has become a fundamental language for web development, enabling interactivity, dynamic content, and enhanced user experiences. With its versatile capabilities and widespread use, it is essential for developers to have a strong understanding of JavaScript concepts and best practices. In this article, we will explore key aspects of JavaScript programming, from basic syntax to advanced techniques, to help you master this powerful language.",
    "",
    "Main Content:",
    "",
    "1. Basic Syntax:",
    "JavaScript is a versatile language that can be utilized for a variety of purposes, from simple animations on websites to complex backend server operations. Let's take a look at the basic syntax of JavaScript:",
    "",
    "Example:",
    "```javascript",
    "// Hello World in JavaScript",
    "console.log(\"Hello, World!\");",
    "```",
    "",
    "2. Variables and Data Types:",
    "In JavaScript, variables are used to store data values. There are different data types in JavaScript, including numbers, strings, booleans, arrays, and objects.",
    "",
    "Example:",
    "```javascript",
    "let name = \"Alice\";",
    "let age = 30;",
    "let isStudent = true;",
    "let colors = [\"red\", \"green\", \"blue\"];",
    "let person = { name: \"Bob\", age: 25 };",
    "```",
    "",
    "3. Functions and Scope:",
    "Functions in JavaScript are blocks of code that can be defined and called to perform specific tasks. Scope refers to the visibility and accessibility of variables within a program.",
    "",
    "Conclusion:",
    "JavaScript is a versatile and powerful language that forms the backbone of modern web development. By mastering its concepts and best practices, developers can create dynamic and interactive web applications that engage users and enhance their online experience.",
    "",
    "Tags: JavaScript, Web Development, Programming, DOM Manipulation, Asynchronous Programming, Functions, Variables, Data Types, Syntax.",
)

