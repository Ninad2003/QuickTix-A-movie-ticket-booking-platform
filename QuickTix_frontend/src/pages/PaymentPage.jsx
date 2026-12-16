import { useState, useEffect } from 'react';
import { useParams, useNavigate, useLocation } from 'react-router-dom';
import { toast } from 'react-hot-toast';
import { CreditCard, Lock, ShieldCheck, Ticket } from 'lucide-react';
import {
    initiatePayment,
    verifyPayment,
    failPayment,
    completeDummyPayment,
    openRazorpayCheckout,
} from '../api/services/paymentService';
import { getBookingById } from '../api/services/bookingService';
import { confirmSeats, unlockSeats } from '../api/services/showSeatService';

export default function PaymentPage() {
    const { bookingId } = useParams();
    const navigate = useNavigate();
    const location = useLocation();

    // Booking details from location state or fetched
    const [booking, setBooking] = useState(location.state?.booking || null);
    const [loading, setLoading] = useState(!location.state?.booking);
    const [processing, setProcessing] = useState(false);
    const [dummyOrder, setDummyOrder] = useState(null);
    const [timeLeft, setTimeLeft] = useState(300); // 5 minutes default

    useEffect(() => {
        if (!booking && bookingId) {
            loadBooking();
        }
    }, [bookingId]);

    const loadBooking = async () => {
        try {
            setLoading(true);
            const response = await getBookingById(bookingId);
            if (response.success) {
                setBooking(response.data);
            } else {
                toast.error('Failed to load booking details');
                navigate('/');
            }
        } catch (error) {
            console.error('Error loading booking:', error);
            toast.error('Error loading booking details');
            navigate('/');
        } finally {
            setLoading(false);
        }
    };

    // Timer countdown
    useEffect(() => {
        const timer = setInterval(() => {
            setTimeLeft((prev) => {
                if (prev <= 1) {
                    clearInterval(timer);
                    toast.error('Session expired. Please try again.');
                    navigate('/');
                    return 0;
                }
                return prev - 1;
            });
        }, 1000);
        return () => clearInterval(timer);
    }, []);

    const formatTime = (seconds) => {
        const mins = Math.floor(seconds / 60);
        const secs = seconds % 60;
        return `${mins}:${secs.toString().padStart(2, '0')}`;
    };

    const finishSuccessfulPayment = async (currentBookingId) => {
        if (booking.sessionId && booking.seatNumbers) {
            try {
                await confirmSeats({
                    showId: booking.showId,
                    bookingId: currentBookingId,
                    userId: booking.userId,
                    sessionId: booking.sessionId,
                    seatNumbers: booking.seatNumbers,
                });
            } catch (confirmError) {
                console.error('[PaymentPage] Explicit confirmation failed (backend may have already confirmed):', confirmError);
            }
        }

        toast.success('Payment successful! Redirecting to your ticket...', { id: 'verify-payment' });
        setProcessing(false);
        setDummyOrder(null);
        navigate(`/ticket/${currentBookingId}`, { replace: true });
    };

    const handlePaymentFailure = async (currentBookingId, error) => {
        console.error('[PaymentPage] Payment failed or cancelled:', error);
        const reason = error?.description || error?.error || 'Payment cancelled by user';

        if (booking.sessionId && booking.seatNumbers) {
            try {
                await unlockSeats({
                    showId: booking.showId,
                    userId: booking.userId,
                    sessionId: booking.sessionId,
                    seatNumbers: booking.seatNumbers,
                });
            } catch (unlockError) {
                console.error('[PaymentPage] Explicit unlock failed:', unlockError);
            }
        }

        try {
            toast.loading('Cancelling booking...', { id: 'cancel-booking' });
            await failPayment({
                bookingId: currentBookingId,
                failureReason: reason,
            });
            toast.error('Payment cancelled. Your seats have been released.', { id: 'cancel-booking' });
        } catch (cancelError) {
            console.error('[PaymentPage] Failed to notify backend of cancellation:', cancelError);
            toast.error('Payment cancelled. Please wait for seat lock to expire.', { id: 'cancel-booking' });
        }

        setDummyOrder(null);
        setProcessing(false);
    };

    const handleDummyPaymentResult = async (successful) => {
        if (!dummyOrder || !booking) return;

        const currentBookingId = booking.id || booking.bookingId;
        setProcessing(true);
        try {
            toast.loading('Recording simulated payment...', { id: 'verify-payment' });
            const result = await completeDummyPayment({
                razorpayOrderId: dummyOrder.razorpayOrderId,
                successful,
            });

            if (!result.success) {
                throw new Error(result.message || 'Dummy payment could not be recorded');
            }

            if (successful && result.data?.status === 'SUCCESS') {
                await finishSuccessfulPayment(currentBookingId);
            } else {
                await handlePaymentFailure(currentBookingId, { error: 'Dummy payment declined' });
            }
        } catch (error) {
            console.error('[PaymentPage] Dummy payment error:', error);
            toast.error(error.message || 'Dummy payment could not be completed', { id: 'verify-payment' });
            setProcessing(false);
        }
    };

    const handlePayment = async () => {
        if (!booking) return;

        const currentBookingId = booking.id || booking.bookingId;

        try {
            setProcessing(true);

            // 1. Initiate Payment - creates Razorpay order
            console.log('[PaymentPage] Initiating payment for booking:', currentBookingId);
            const initResponse = await initiatePayment({
                bookingId: currentBookingId,
                amount: booking.totalAmount || booking.amount,
                currency: 'INR',
                userId: booking.userId
            });

            if (!initResponse.success) {
                throw new Error(initResponse.message || 'Payment initiation failed');
            }

            const { razorpayOrderId, amount, currency, keyId, gateway } = initResponse.data;
            console.log('[PaymentPage] Payment initiated, orderId:', razorpayOrderId);

            if (gateway === 'dummy') {
                setDummyOrder({ razorpayOrderId });
                setProcessing(false);
                return;
            }

            // 2. Open Razorpay Checkout Modal
            await openRazorpayCheckout({
                orderId: razorpayOrderId,
                keyId,
                amount: amount * 100, // Convert to paise
                currency: currency,
                name: 'QuickTix',
                description: `Booking #${currentBookingId}`,
                prefill: {
                    email: booking.userEmail || '',
                },
                onSuccess: async (response) => {
                    console.log('[PaymentPage] Razorpay success response:', response);
                    try {
                        toast.loading('Verifying payment...', { id: 'verify-payment' });

                        // 3. Verify Payment with backend
                        const verifyRes = await verifyPayment({
                            razorpayOrderId: response.razorpay_order_id,
                            razorpayPaymentId: response.razorpay_payment_id,
                            razorpaySignature: response.razorpay_signature
                        });

                        if (verifyRes.success) {
                            await finishSuccessfulPayment(currentBookingId);
                        } else {
                            throw new Error(verifyRes.message || 'Payment verification failed');
                        }
                    } catch (verifyError) {
                        console.error('[PaymentPage] Verification error:', verifyError);
                        toast.error('Payment verification failed. Please contact support.', { id: 'verify-payment' });
                        setProcessing(false);
                    }
                },
                onFailure: (error) => handlePaymentFailure(currentBookingId, error),
            });

        } catch (error) {
            console.error('[PaymentPage] Payment error:', error);
            toast.error(error.message || 'Failed to process payment');
            setProcessing(false);
        }
    };

    if (loading) {
        return (
            <div className="min-h-screen bg-neutral-900 flex items-center justify-center text-white">
                <div className="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-red-600"></div>
            </div>
        );
    }

    if (!booking) return null;

    return (
        <div className="min-h-screen bg-neutral-900 text-white flex flex-col items-center justify-center p-4">
            <div className="max-w-md w-full bg-neutral-800 rounded-xl shadow-2xl p-6 border border-neutral-700">

                {/* Header */}
                <div className="flex items-center justify-between mb-6">
                    <h2 className="text-2xl font-bold flex items-center gap-2">
                        <ShieldCheck className="w-6 h-6 text-green-500" />
                        Secure Payment
                    </h2>
                    <div className="flex items-center gap-1 text-amber-500 bg-amber-500/10 px-3 py-1 rounded-full text-sm font-medium">
                        <Lock className="w-3 h-3" />
                        {formatTime(timeLeft)}
                    </div>
                </div>

                {/* Booking Summary */}
                <div className="space-y-4 mb-8">
                    <div className="bg-neutral-900/50 p-4 rounded-lg border border-neutral-700">
                        <p className="text-neutral-400 text-sm">Amount to Pay</p>
                        <p className="text-3xl font-bold text-white">₹{booking.totalAmount || booking.amount}</p>
                    </div>

                    <div className="space-y-2 text-sm text-neutral-300">
                        <div className="flex justify-between">
                            <span>Booking ID</span>
                            <span className="font-mono">{booking.id || bookingId}</span>
                        </div>
                        <div className="flex justify-between">
                            <span>Tickets</span>
                            <span>{booking.seatCount || 1} Seats</span>
                        </div>
                    </div>
                </div>

                {/* Pay Button */}
                <button
                    onClick={handlePayment}
                    disabled={processing}
                    className="w-full bg-red-600 hover:bg-red-700 text-white font-bold py-4 rounded-lg flex items-center justify-center gap-2 transition-all disabled:opacity-50 disabled:cursor-not-allowed"
                >
                    {processing ? (
                        <>
                            <div className="animate-spin rounded-full h-5 w-5 border-t-2 border-b-2 border-white"></div>
                            Processing...
                        </>
                    ) : (
                        <>
                            <CreditCard className="w-5 h-5" />
                            Pay ₹{booking.totalAmount || booking.amount}
                        </>
                    )}
                </button>

                <p className="mt-4 text-center text-xs text-neutral-500 flex items-center justify-center gap-1">
                    <Lock className="w-3 h-3" />
                    {dummyOrder ? 'Dummy checkout — no real payment is processed' : 'Payments provided by Razorpay'}
                </p>
            </div>

            {dummyOrder && (
                <div className="fixed inset-0 z-[100] flex items-center justify-center bg-black/80 p-4">
                    <div
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="dummy-checkout-title"
                        className="w-full max-w-md rounded-xl border border-neutral-700 bg-neutral-800 p-6 shadow-2xl"
                    >
                        <div className="mb-5 flex items-start justify-between">
                            <div>
                                <h2 id="dummy-checkout-title" className="text-xl font-bold text-white">
                                    QuickTix Dummy Checkout
                                </h2>
                                <p className="mt-1 text-sm text-green-400">Development simulation</p>
                            </div>
                            <button
                                type="button"
                                onClick={() => handleDummyPaymentResult(false)}
                                disabled={processing}
                                aria-label="Cancel dummy payment"
                                className="text-neutral-400 hover:text-white disabled:opacity-50"
                            >
                                ✕
                            </button>
                        </div>
                        <div className="mb-5 rounded-lg bg-neutral-900 p-4">
                            <p className="text-sm text-neutral-400">Booking #{booking.id || bookingId}</p>
                            <p className="mt-1 text-2xl font-bold text-white">
                                ₹{booking.totalAmount || booking.amount}
                            </p>
                        </div>
                        <p className="mb-6 text-sm text-neutral-300">
                            No real payment will be made. Choose an outcome to test the booking flow.
                        </p>
                        <div className="space-y-3">
                            <button
                                type="button"
                                onClick={() => handleDummyPaymentResult(true)}
                                disabled={processing}
                                className="w-full rounded-lg bg-green-600 px-4 py-3 font-semibold text-white hover:bg-green-700 disabled:opacity-50"
                            >
                                {processing ? 'Processing...' : 'Simulate successful payment'}
                            </button>
                            <button
                                type="button"
                                onClick={() => handleDummyPaymentResult(false)}
                                disabled={processing}
                                className="w-full rounded-lg border border-neutral-600 px-4 py-3 font-semibold text-neutral-200 hover:bg-neutral-700 disabled:opacity-50"
                            >
                                Simulate failed payment
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}
