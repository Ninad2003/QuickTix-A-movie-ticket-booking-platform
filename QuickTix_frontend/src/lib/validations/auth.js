import { z } from 'zod';

/**
 * Login form validation schema
 */
export const loginSchema = z.object({
    email: z
        .string()
        .min(1, 'Email is required')
        .email('Please enter a valid email address'),
    password: z
        .string()
        .min(1, 'Password is required')
        .min(6, 'Password must be at least 6 characters'),
});

/**
 * Registration form validation schema
 */
export const registerSchema = z
    .object({
        name: z
            .string()
            .min(1, 'Name is required')
            .min(2, 'Name must be at least 2 characters')
            .max(50, 'Name must be less than 50 characters')
            .regex(/^[a-zA-Z\s]+$/, 'Name can only contain letters and spaces'),
        email: z
            .string()
            .min(1, 'Email is required')
            .email('Please enter a valid email address'),
        phone: z
            .string()
            .min(1, 'Phone number is required')
            .regex(/^[6-9]\d{9}$/, 'Please enter a valid 10-digit Indian phone number'),
        password: z
            .string()
            .min(1, 'Password is required')
            .min(6, 'Password must be at least 6 characters')
            .max(50, 'Password must be less than 50 characters'),
        confirmPassword: z
            .string()
            .min(1, 'Please confirm your password'),
    })
    .refine((data) => data.password === data.confirmPassword, {
        message: 'Passwords do not match',
        path: ['confirmPassword'],
    });

// Export types for TypeScript-like inference
export const loginSchemaType = loginSchema;
export const registerSchemaType = registerSchema;
