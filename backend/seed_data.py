"""
Seed the database with 75 curated DSA problems across 8 topics.
Run: python seed_data.py
"""
from database import engine, SessionLocal, Base
from models import Problem

# Create all tables
Base.metadata.create_all(bind=engine)

PROBLEMS = [
    # ─── Arrays (10) ─────────────────────────────────────────
    {"title": "Two Sum", "difficulty": "Easy", "topic": "Arrays",
     "description": "Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target. You may assume that each input would have exactly one solution, and you may not use the same element twice.",
     "link": "https://leetcode.com/problems/two-sum/"},
    {"title": "Best Time to Buy and Sell Stock", "difficulty": "Easy", "topic": "Arrays",
     "description": "You are given an array prices where prices[i] is the price of a given stock on the ith day. You want to maximize your profit by choosing a single day to buy one stock and choosing a different day in the future to sell that stock. Return the maximum profit you can achieve from this transaction.",
     "link": "https://leetcode.com/problems/best-time-to-buy-and-sell-stock/"},
    {"title": "Contains Duplicate", "difficulty": "Easy", "topic": "Arrays",
     "description": "Given an integer array nums, return true if any value appears at least twice in the array, and return false if every element is distinct.",
     "link": "https://leetcode.com/problems/contains-duplicate/"},
    {"title": "Maximum Subarray", "difficulty": "Easy", "topic": "Arrays",
     "description": "Given an integer array nums, find the subarray with the largest sum, and return its sum. A subarray is a contiguous non-empty sequence of elements within an array.",
     "link": "https://leetcode.com/problems/maximum-subarray/"},
    {"title": "Product of Array Except Self", "difficulty": "Medium", "topic": "Arrays",
     "description": "Given an integer array nums, return an array answer such that answer[i] is equal to the product of all the elements of nums except nums[i]. You must solve it in O(n) time without using division.",
     "link": "https://leetcode.com/problems/product-of-array-except-self/"},
    {"title": "3Sum", "difficulty": "Medium", "topic": "Arrays",
     "description": "Given an integer array nums, return all the triplets [nums[i], nums[j], nums[k]] such that i != j, i != k, and j != k, and nums[i] + nums[j] + nums[k] == 0. The solution set must not contain duplicate triplets.",
     "link": "https://leetcode.com/problems/3sum/"},
    {"title": "Container With Most Water", "difficulty": "Medium", "topic": "Arrays",
     "description": "You are given an integer array height of length n. There are n vertical lines drawn such that the two endpoints of the ith line are (i, 0) and (i, height[i]). Find two lines that together with the x-axis form a container, such that the container contains the most water.",
     "link": "https://leetcode.com/problems/container-with-most-water/"},
    {"title": "Merge Intervals", "difficulty": "Medium", "topic": "Arrays",
     "description": "Given an array of intervals where intervals[i] = [starti, endi], merge all overlapping intervals, and return an array of the non-overlapping intervals that cover all the intervals in the input.",
     "link": "https://leetcode.com/problems/merge-intervals/"},
    {"title": "Trapping Rain Water", "difficulty": "Hard", "topic": "Arrays",
     "description": "Given n non-negative integers representing an elevation map where the width of each bar is 1, compute how much water it can trap after raining.",
     "link": "https://leetcode.com/problems/trapping-rain-water/"},
    {"title": "First Missing Positive", "difficulty": "Hard", "topic": "Arrays",
     "description": "Given an unsorted integer array nums, return the smallest missing positive integer. You must implement an algorithm that runs in O(n) time and uses O(1) auxiliary space.",
     "link": "https://leetcode.com/problems/first-missing-positive/"},

    # ─── Strings (9) ─────────────────────────────────────────
    {"title": "Valid Anagram", "difficulty": "Easy", "topic": "Strings",
     "description": "Given two strings s and t, return true if t is an anagram of s, and false otherwise. An anagram is a word or phrase formed by rearranging the letters of a different word or phrase.",
     "link": "https://leetcode.com/problems/valid-anagram/"},
    {"title": "Valid Palindrome", "difficulty": "Easy", "topic": "Strings",
     "description": "A phrase is a palindrome if, after converting all uppercase letters into lowercase letters and removing all non-alphanumeric characters, it reads the same forward and backward.",
     "link": "https://leetcode.com/problems/valid-palindrome/"},
    {"title": "Reverse String", "difficulty": "Easy", "topic": "Strings",
     "description": "Write a function that reverses a string. The input string is given as an array of characters s. You must do this by modifying the input array in-place with O(1) extra memory.",
     "link": "https://leetcode.com/problems/reverse-string/"},
    {"title": "Longest Substring Without Repeating Characters", "difficulty": "Medium", "topic": "Strings",
     "description": "Given a string s, find the length of the longest substring without repeating characters.",
     "link": "https://leetcode.com/problems/longest-substring-without-repeating-characters/"},
    {"title": "Group Anagrams", "difficulty": "Medium", "topic": "Strings",
     "description": "Given an array of strings strs, group the anagrams together. You can return the answer in any order.",
     "link": "https://leetcode.com/problems/group-anagrams/"},
    {"title": "Longest Palindromic Substring", "difficulty": "Medium", "topic": "Strings",
     "description": "Given a string s, return the longest palindromic substring in s.",
     "link": "https://leetcode.com/problems/longest-palindromic-substring/"},
    {"title": "String to Integer (atoi)", "difficulty": "Medium", "topic": "Strings",
     "description": "Implement the myAtoi(string s) function, which converts a string to a 32-bit signed integer. The algorithm reads in and ignores any leading whitespace, checks for sign, reads digits, and clamps to [-2^31, 2^31 - 1].",
     "link": "https://leetcode.com/problems/string-to-integer-atoi/"},
    {"title": "Minimum Window Substring", "difficulty": "Hard", "topic": "Strings",
     "description": "Given two strings s and t of lengths m and n respectively, return the minimum window substring of s such that every character in t (including duplicates) is included in the window.",
     "link": "https://leetcode.com/problems/minimum-window-substring/"},
    {"title": "Longest Valid Parentheses", "difficulty": "Hard", "topic": "Strings",
     "description": "Given a string containing just the characters '(' and ')', return the length of the longest valid (well-formed) parentheses substring.",
     "link": "https://leetcode.com/problems/longest-valid-parentheses/"},

    # ─── Binary Search (9) ────────────────────────────────────
    {"title": "Binary Search", "difficulty": "Easy", "topic": "Binary Search",
     "description": "Given an array of integers nums which is sorted in ascending order, and an integer target, write a function to search target in nums. If target exists, then return its index. Otherwise, return -1.",
     "link": "https://leetcode.com/problems/binary-search/"},
    {"title": "First Bad Version", "difficulty": "Easy", "topic": "Binary Search",
     "description": "You are a product manager and currently leading a team to develop a new product. Suppose you have n versions [1, 2, ..., n] and you want to find out the first bad one, which causes all the following ones to be bad.",
     "link": "https://leetcode.com/problems/first-bad-version/"},
    {"title": "Search Insert Position", "difficulty": "Easy", "topic": "Binary Search",
     "description": "Given a sorted array of distinct integers and a target value, return the index if the target is found. If not, return the index where it would be if it were inserted in order.",
     "link": "https://leetcode.com/problems/search-insert-position/"},
    {"title": "Search in Rotated Sorted Array", "difficulty": "Medium", "topic": "Binary Search",
     "description": "There is an integer array nums sorted in ascending order (with distinct values). Prior to being passed to your function, nums is possibly rotated. Given the array nums after the rotation and an integer target, return the index of target, or -1 if it is not in nums.",
     "link": "https://leetcode.com/problems/search-in-rotated-sorted-array/"},
    {"title": "Find Minimum in Rotated Sorted Array", "difficulty": "Medium", "topic": "Binary Search",
     "description": "Suppose an array of length n sorted in ascending order is rotated between 1 and n times. Given the sorted rotated array nums of unique elements, return the minimum element of this array in O(log n) time.",
     "link": "https://leetcode.com/problems/find-minimum-in-rotated-sorted-array/"},
    {"title": "Search a 2D Matrix", "difficulty": "Medium", "topic": "Binary Search",
     "description": "You are given an m x n integer matrix with each row sorted in non-decreasing order. The first integer of each row is greater than the last integer of the previous row. Given an integer target, return true if target is in matrix.",
     "link": "https://leetcode.com/problems/search-a-2d-matrix/"},
    {"title": "Koko Eating Bananas", "difficulty": "Medium", "topic": "Binary Search",
     "description": "Koko loves to eat bananas. There are n piles of bananas, the ith pile has piles[i] bananas. Koko can decide her bananas-per-hour eating speed k. Return the minimum integer k such that she can eat all the bananas within h hours.",
     "link": "https://leetcode.com/problems/koko-eating-bananas/"},
    {"title": "Median of Two Sorted Arrays", "difficulty": "Hard", "topic": "Binary Search",
     "description": "Given two sorted arrays nums1 and nums2 of size m and n respectively, return the median of the two sorted arrays. The overall run time complexity should be O(log (m+n)).",
     "link": "https://leetcode.com/problems/median-of-two-sorted-arrays/"},
    {"title": "Split Array Largest Sum", "difficulty": "Hard", "topic": "Binary Search",
     "description": "Given an integer array nums and an integer k, split nums into k non-empty subarrays such that the largest sum of any subarray is minimized. Return the minimized largest sum.",
     "link": "https://leetcode.com/problems/split-array-largest-sum/"},

    # ─── Linked List (9) ──────────────────────────────────────
    {"title": "Reverse Linked List", "difficulty": "Easy", "topic": "Linked List",
     "description": "Given the head of a singly linked list, reverse the list, and return the reversed list.",
     "link": "https://leetcode.com/problems/reverse-linked-list/"},
    {"title": "Linked List Cycle", "difficulty": "Easy", "topic": "Linked List",
     "description": "Given head, the head of a linked list, determine if the linked list has a cycle in it. There is a cycle if some node in the list can be reached again by continuously following the next pointer.",
     "link": "https://leetcode.com/problems/linked-list-cycle/"},
    {"title": "Merge Two Sorted Lists", "difficulty": "Easy", "topic": "Linked List",
     "description": "You are given the heads of two sorted linked lists list1 and list2. Merge the two lists into one sorted list by splicing together the nodes of the first two lists. Return the head of the merged linked list.",
     "link": "https://leetcode.com/problems/merge-two-sorted-lists/"},
    {"title": "Remove Nth Node From End of List", "difficulty": "Medium", "topic": "Linked List",
     "description": "Given the head of a linked list, remove the nth node from the end of the list and return its head.",
     "link": "https://leetcode.com/problems/remove-nth-node-from-end-of-list/"},
    {"title": "Add Two Numbers", "difficulty": "Medium", "topic": "Linked List",
     "description": "You are given two non-empty linked lists representing two non-negative integers. The digits are stored in reverse order, and each of their nodes contains a single digit. Add the two numbers and return the sum as a linked list.",
     "link": "https://leetcode.com/problems/add-two-numbers/"},
    {"title": "Reorder List", "difficulty": "Medium", "topic": "Linked List",
     "description": "You are given the head of a singly linked-list. Reorder the list in the form: L0 → Ln → L1 → Ln-1 → L2 → Ln-2 → …",
     "link": "https://leetcode.com/problems/reorder-list/"},
    {"title": "Copy List with Random Pointer", "difficulty": "Medium", "topic": "Linked List",
     "description": "A linked list of length n is given such that each node contains an additional random pointer, which could point to any node in the list, or null. Construct a deep copy of the list.",
     "link": "https://leetcode.com/problems/copy-list-with-random-pointer/"},
    {"title": "Merge k Sorted Lists", "difficulty": "Hard", "topic": "Linked List",
     "description": "You are given an array of k linked-lists lists, each linked-list is sorted in ascending order. Merge all the linked-lists into one sorted linked-list and return it.",
     "link": "https://leetcode.com/problems/merge-k-sorted-lists/"},
    {"title": "Reverse Nodes in k-Group", "difficulty": "Hard", "topic": "Linked List",
     "description": "Given the head of a linked list, reverse the nodes of the list k at a time, and return the modified list. k is a positive integer and is less than or equal to the length of the linked list.",
     "link": "https://leetcode.com/problems/reverse-nodes-in-k-group/"},

    # ─── Stack & Queue (9) ────────────────────────────────────
    {"title": "Valid Parentheses", "difficulty": "Easy", "topic": "Stack & Queue",
     "description": "Given a string s containing just the characters '(', ')', '{', '}', '[' and ']', determine if the input string is valid. An input string is valid if open brackets are closed by the same type and in the correct order.",
     "link": "https://leetcode.com/problems/valid-parentheses/"},
    {"title": "Min Stack", "difficulty": "Easy", "topic": "Stack & Queue",
     "description": "Design a stack that supports push, pop, top, and retrieving the minimum element in constant time.",
     "link": "https://leetcode.com/problems/min-stack/"},
    {"title": "Implement Queue using Stacks", "difficulty": "Easy", "topic": "Stack & Queue",
     "description": "Implement a first in first out (FIFO) queue using only two stacks. The implemented queue should support all the functions of a normal queue (push, peek, pop, and empty).",
     "link": "https://leetcode.com/problems/implement-queue-using-stacks/"},
    {"title": "Daily Temperatures", "difficulty": "Medium", "topic": "Stack & Queue",
     "description": "Given an array of integers temperatures represents the daily temperatures, return an array answer such that answer[i] is the number of days you have to wait after the ith day to get a warmer temperature.",
     "link": "https://leetcode.com/problems/daily-temperatures/"},
    {"title": "Evaluate Reverse Polish Notation", "difficulty": "Medium", "topic": "Stack & Queue",
     "description": "You are given an array of strings tokens that represents an arithmetic expression in a Reverse Polish Notation. Evaluate the expression and return an integer that represents the value of the expression.",
     "link": "https://leetcode.com/problems/evaluate-reverse-polish-notation/"},
    {"title": "Next Greater Element I", "difficulty": "Medium", "topic": "Stack & Queue",
     "description": "The next greater element of some element x in an array is the first greater element that is to the right of x. You are given two distinct 0-indexed integer arrays nums1 and nums2. Return an array ans of length nums1.length.",
     "link": "https://leetcode.com/problems/next-greater-element-i/"},
    {"title": "Sliding Window Maximum", "difficulty": "Hard", "topic": "Stack & Queue",
     "description": "You are given an array of integers nums, there is a sliding window of size k which is moving from the very left of the array to the very right. Return the max sliding window for each position.",
     "link": "https://leetcode.com/problems/sliding-window-maximum/"},
    {"title": "Largest Rectangle in Histogram", "difficulty": "Hard", "topic": "Stack & Queue",
     "description": "Given an array of integers heights representing the histogram's bar height where the width of each bar is 1, return the area of the largest rectangle in the histogram.",
     "link": "https://leetcode.com/problems/largest-rectangle-in-histogram/"},
    {"title": "Car Fleet", "difficulty": "Medium", "topic": "Stack & Queue",
     "description": "There are n cars going to the same destination along a one-lane road. Each car i has a position and speed. A car can never pass another car but can catch up and then travel at the slower car's speed. Return the number of car fleets.",
     "link": "https://leetcode.com/problems/car-fleet/"},

    # ─── Trees (10) ───────────────────────────────────────────
    {"title": "Maximum Depth of Binary Tree", "difficulty": "Easy", "topic": "Trees",
     "description": "Given the root of a binary tree, return its maximum depth. A binary tree's maximum depth is the number of nodes along the longest path from the root node down to the farthest leaf node.",
     "link": "https://leetcode.com/problems/maximum-depth-of-binary-tree/"},
    {"title": "Invert Binary Tree", "difficulty": "Easy", "topic": "Trees",
     "description": "Given the root of a binary tree, invert the tree, and return its root. Inverting means swapping the left and right children of every node.",
     "link": "https://leetcode.com/problems/invert-binary-tree/"},
    {"title": "Same Tree", "difficulty": "Easy", "topic": "Trees",
     "description": "Given the roots of two binary trees p and q, write a function to check if they are the same or not. Two binary trees are considered the same if they are structurally identical, and the nodes have the same value.",
     "link": "https://leetcode.com/problems/same-tree/"},
    {"title": "Binary Tree Level Order Traversal", "difficulty": "Medium", "topic": "Trees",
     "description": "Given the root of a binary tree, return the level order traversal of its nodes' values (i.e., from left to right, level by level).",
     "link": "https://leetcode.com/problems/binary-tree-level-order-traversal/"},
    {"title": "Validate Binary Search Tree", "difficulty": "Medium", "topic": "Trees",
     "description": "Given the root of a binary tree, determine if it is a valid binary search tree (BST). A valid BST has the property that all nodes in the left subtree are less than the root, and all nodes in the right subtree are greater.",
     "link": "https://leetcode.com/problems/validate-binary-search-tree/"},
    {"title": "Lowest Common Ancestor of a BST", "difficulty": "Medium", "topic": "Trees",
     "description": "Given a binary search tree (BST), find the lowest common ancestor (LCA) node of two given nodes in the BST. The LCA is the lowest node that has both p and q as descendants.",
     "link": "https://leetcode.com/problems/lowest-common-ancestor-of-a-binary-search-tree/"},
    {"title": "Kth Smallest Element in a BST", "difficulty": "Medium", "topic": "Trees",
     "description": "Given the root of a binary search tree, and an integer k, return the kth smallest value (1-indexed) of all the values of the nodes in the tree.",
     "link": "https://leetcode.com/problems/kth-smallest-element-in-a-bst/"},
    {"title": "Binary Tree Maximum Path Sum", "difficulty": "Hard", "topic": "Trees",
     "description": "A path in a binary tree is a sequence of nodes where each pair of adjacent nodes in the sequence has an edge connecting them. Given the root, return the maximum path sum of any non-empty path.",
     "link": "https://leetcode.com/problems/binary-tree-maximum-path-sum/"},
    {"title": "Serialize and Deserialize Binary Tree", "difficulty": "Hard", "topic": "Trees",
     "description": "Design an algorithm to serialize and deserialize a binary tree. Serialization is the process of converting a tree to a string, and deserialization is reconstructing the tree from the string.",
     "link": "https://leetcode.com/problems/serialize-and-deserialize-binary-tree/"},
    {"title": "Construct Binary Tree from Preorder and Inorder Traversal", "difficulty": "Hard", "topic": "Trees",
     "description": "Given two integer arrays preorder and inorder where preorder is the preorder traversal and inorder is the inorder traversal of the same tree, construct and return the binary tree.",
     "link": "https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/"},

    # ─── Graphs (9) ───────────────────────────────────────────
    {"title": "Number of Islands", "difficulty": "Easy", "topic": "Graphs",
     "description": "Given an m x n 2D binary grid which represents a map of '1's (land) and '0's (water), return the number of islands. An island is surrounded by water and is formed by connecting adjacent lands horizontally or vertically.",
     "link": "https://leetcode.com/problems/number-of-islands/"},
    {"title": "Flood Fill", "difficulty": "Easy", "topic": "Graphs",
     "description": "An image is represented by an m x n integer grid where image[i][j] represents the pixel value. Perform a flood fill starting from pixel (sr, sc) with the new color.",
     "link": "https://leetcode.com/problems/flood-fill/"},
    {"title": "Clone Graph", "difficulty": "Medium", "topic": "Graphs",
     "description": "Given a reference of a node in a connected undirected graph, return a deep copy (clone) of the graph.",
     "link": "https://leetcode.com/problems/clone-graph/"},
    {"title": "Course Schedule", "difficulty": "Medium", "topic": "Graphs",
     "description": "There are a total of numCourses courses you have to take. You are given an array prerequisites where prerequisites[i] = [ai, bi] indicates that you must take course bi first. Return true if you can finish all courses.",
     "link": "https://leetcode.com/problems/course-schedule/"},
    {"title": "Pacific Atlantic Water Flow", "difficulty": "Medium", "topic": "Graphs",
     "description": "There is an m x n rectangular island. Water can flow in four directions. Return a 2D list of grid coordinates where water can flow to both the Pacific and Atlantic oceans.",
     "link": "https://leetcode.com/problems/pacific-atlantic-water-flow/"},
    {"title": "Graph Valid Tree", "difficulty": "Medium", "topic": "Graphs",
     "description": "Given n nodes labeled from 0 to n-1 and a list of undirected edges, determine whether these edges make up a valid tree. A valid tree is a connected acyclic graph.",
     "link": "https://leetcode.com/problems/graph-valid-tree/"},
    {"title": "Word Ladder", "difficulty": "Hard", "topic": "Graphs",
     "description": "A transformation sequence from word beginWord to word endWord using a dictionary wordList is a sequence of words such that every adjacent pair of words differs by a single letter. Return the number of words in the shortest transformation sequence.",
     "link": "https://leetcode.com/problems/word-ladder/"},
    {"title": "Alien Dictionary", "difficulty": "Hard", "topic": "Graphs",
     "description": "There is a new alien language that uses the English alphabet. The order of the letters is unknown. You are given a list of strings words from the alien language's dictionary sorted lexicographically. Derive the order of letters.",
     "link": "https://leetcode.com/problems/alien-dictionary/"},
    {"title": "Shortest Path in Binary Matrix", "difficulty": "Hard", "topic": "Graphs",
     "description": "Given an n x n binary matrix grid, return the length of the shortest clear path in the matrix. A clear path goes from top-left to bottom-right. If there is no such path, return -1.",
     "link": "https://leetcode.com/problems/shortest-path-in-binary-matrix/"},

    # ─── Dynamic Programming (10) ────────────────────────────
    {"title": "Climbing Stairs", "difficulty": "Easy", "topic": "Dynamic Programming",
     "description": "You are climbing a staircase. It takes n steps to reach the top. Each time you can either climb 1 or 2 steps. In how many distinct ways can you climb to the top?",
     "link": "https://leetcode.com/problems/climbing-stairs/"},
    {"title": "House Robber", "difficulty": "Easy", "topic": "Dynamic Programming",
     "description": "You are a professional robber planning to rob houses along a street. Each house has a certain amount of money stashed. Adjacent houses have security systems connected. Determine the maximum amount of money you can rob tonight without alerting the police.",
     "link": "https://leetcode.com/problems/house-robber/"},
    {"title": "Coin Change", "difficulty": "Medium", "topic": "Dynamic Programming",
     "description": "You are given an integer array coins representing coins of different denominations and an integer amount representing a total amount of money. Return the fewest number of coins that you need to make up that amount.",
     "link": "https://leetcode.com/problems/coin-change/"},
    {"title": "Longest Increasing Subsequence", "difficulty": "Medium", "topic": "Dynamic Programming",
     "description": "Given an integer array nums, return the length of the longest strictly increasing subsequence.",
     "link": "https://leetcode.com/problems/longest-increasing-subsequence/"},
    {"title": "Word Break", "difficulty": "Medium", "topic": "Dynamic Programming",
     "description": "Given a string s and a dictionary of strings wordDict, return true if s can be segmented into a space-separated sequence of one or more dictionary words.",
     "link": "https://leetcode.com/problems/word-break/"},
    {"title": "Unique Paths", "difficulty": "Medium", "topic": "Dynamic Programming",
     "description": "There is a robot on an m x n grid. The robot is initially located at the top-left corner. The robot can only move either down or right at any point in time. How many possible unique paths are there to reach the bottom-right corner?",
     "link": "https://leetcode.com/problems/unique-paths/"},
    {"title": "Longest Common Subsequence", "difficulty": "Hard", "topic": "Dynamic Programming",
     "description": "Given two strings text1 and text2, return the length of their longest common subsequence. If there is no common subsequence, return 0.",
     "link": "https://leetcode.com/problems/longest-common-subsequence/"},
    {"title": "Edit Distance", "difficulty": "Hard", "topic": "Dynamic Programming",
     "description": "Given two strings word1 and word2, return the minimum number of operations required to convert word1 to word2. You have three operations: Insert, Delete, Replace a character.",
     "link": "https://leetcode.com/problems/edit-distance/"},
    {"title": "Regular Expression Matching", "difficulty": "Hard", "topic": "Dynamic Programming",
     "description": "Given an input string s and a pattern p, implement regular expression matching with support for '.' and '*' where '.' matches any single character and '*' matches zero or more of the preceding element.",
     "link": "https://leetcode.com/problems/regular-expression-matching/"},
    {"title": "Burst Balloons", "difficulty": "Hard", "topic": "Dynamic Programming",
     "description": "You are given n balloons, indexed from 0 to n-1. Each balloon is painted with a number on it represented by an array nums. You are asked to burst all the balloons. Return the maximum coins you can collect by bursting the balloons wisely.",
     "link": "https://leetcode.com/problems/burst-balloons/"},
]


def seed():
    """Insert all problems into the database."""
    db = SessionLocal()
    try:
        # Check if already seeded
        existing_count = db.query(Problem).count()
        if existing_count > 0:
            print(f"Database already has {existing_count} problems. Skipping seed.")
            return

        for p in PROBLEMS:
            problem = Problem(**p)
            db.add(problem)

        db.commit()
        print(f"Successfully seeded {len(PROBLEMS)} problems!")

        # Print summary by topic
        topics = {}
        for p in PROBLEMS:
            topic = p["topic"]
            difficulty = p["difficulty"]
            if topic not in topics:
                topics[topic] = {"Easy": 0, "Medium": 0, "Hard": 0}
            topics[topic][difficulty] += 1

        print("\n--- Problem Distribution ---")
        print(f"{'Topic':<25} {'Easy':>5} {'Medium':>7} {'Hard':>5} {'Total':>6}")
        print("-" * 50)
        for topic, counts in topics.items():
            total = sum(counts.values())
            print(f"{topic:<25} {counts['Easy']:>5} {counts['Medium']:>7} {counts['Hard']:>5} {total:>6}")
        print("-" * 50)
        print(f"{'TOTAL':<25} {sum(t['Easy'] for t in topics.values()):>5} {sum(t['Medium'] for t in topics.values()):>7} {sum(t['Hard'] for t in topics.values()):>5} {len(PROBLEMS):>6}")

    finally:
        db.close()


if __name__ == "__main__":
    seed()
