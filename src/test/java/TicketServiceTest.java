import org.junit.jupiter.api.Test;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.seatbooking.SeatReservationService;
import uk.gov.dwp.uc.pairtest.TicketServiceImpl;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class TicketServiceTest {
    TicketPaymentService mockTicketPaymentService = mock(TicketPaymentService.class);
    SeatReservationService mockSeatReservationService = mock(SeatReservationService.class);
    private TicketServiceImpl ticketService = new TicketServiceImpl(mockTicketPaymentService, mockSeatReservationService);

    @Test
    public void testInvalidAccountId() {

        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) -1, null);
                        });

        assertTrue(exception.getMessage().contains("Ticket ID must be greater than 0 and non null."));
    }

    @Test
    public void testInvalidAccountIdForNull() {

        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets(null, null);
                        });

        assertTrue(exception.getMessage().contains("Ticket ID must be greater than 0 and non null."));
    }

    @Test
    public void testInvalidTicketTypeRequestsForNULL() {

        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) 1, null);
                        });

        assertTrue(exception.getMessage().contains("NULL POINTER, no ticketTypeRequests present."));
    }

    @Test
    public void testInvalidTicketTypeRequestsForSize() {
        TicketTypeRequest[] ticketTypeRequests = {};
        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) 1, ticketTypeRequests);
                        });

        assertTrue(exception.getMessage().contains("0, no ticketTypeRequests present."));
    }

    @Test
    public void testInvalidTicketTypeRequestsForNull() {
        TicketTypeRequest[] ticketTypeRequests = {null};
        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) 1, ticketTypeRequests);
                        });

        assertTrue(exception.getMessage().contains("Invalid TicketTypeRequest present: NULL POINTER."));
    }

    @Test
    public void testInvalidTicketTypeRequestForGreaterThan25() {
        TicketTypeRequest ticketTypeRequest = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 30);
        TicketTypeRequest[] ticketTypeRequests = {ticketTypeRequest};
        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) 1, ticketTypeRequests);
                        });

        assertTrue(exception.getMessage().contains("Number of tickets must be in range 1-25."));
    }

    @Test
    public void testInvalidTicketTypeRequestForLessThan1() {
        TicketTypeRequest ticketTypeRequest = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 0);
        TicketTypeRequest[] ticketTypeRequests = {ticketTypeRequest};
        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) 1, ticketTypeRequests);
                        });

        assertTrue(exception.getMessage().contains("Number of tickets must be in range 1-25."));
    }

    @Test
    public void testInvalidTicketTypeRequestForNull() {
        TicketTypeRequest ticketTypeRequest = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 5);
        TicketTypeRequest[] ticketTypeRequests = {ticketTypeRequest, null};
        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) 1, ticketTypeRequests);
                        });

        assertTrue(exception.getMessage().contains("Invalid TicketTypeRequest present: NULL POINTER."));
    }

    @Test
    public void testInvalidTicketCount() {
        TicketTypeRequest ticketTypeRequest1 = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 20);
        TicketTypeRequest ticketTypeRequest2 = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 20);
        TicketTypeRequest[] ticketTypeRequests = {ticketTypeRequest1, ticketTypeRequest2};
        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) 1, ticketTypeRequests);
                        });

        assertTrue(exception.getMessage().contains("Maximum of 25 tickets that can be purchased at a time."));
    }

    @Test
    public void testInvalidTicketNoAdultPresentOnlyChild() {
        TicketTypeRequest ticketTypeRequest1 = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 20);
        TicketTypeRequest ticketTypeRequest2 = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 4);
        TicketTypeRequest[] ticketTypeRequests = {ticketTypeRequest1, ticketTypeRequest2};
        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) 1, ticketTypeRequests);
                        });

        assertTrue(exception.getMessage().contains("Child and Infant tickets cannot be purchased without purchasing an Adult ticket."));
    }

    @Test
    public void testInvalidTicketNoAdultPresentOnlyInfant() {
        TicketTypeRequest ticketTypeRequest1 = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 20);
        TicketTypeRequest ticketTypeRequest2 = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 4);
        TicketTypeRequest[] ticketTypeRequests = {ticketTypeRequest1, ticketTypeRequest2};
        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) 1, ticketTypeRequests);
                        });

        assertTrue(exception.getMessage().contains("Child and Infant tickets cannot be purchased without purchasing an Adult ticket."));
    }

    @Test
    public void testInvalidTicketNoAdultPresent() {
        TicketTypeRequest ticketTypeRequest1 = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 20);
        TicketTypeRequest ticketTypeRequest2 = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 4);
        TicketTypeRequest[] ticketTypeRequests = {ticketTypeRequest1, ticketTypeRequest2};
        InvalidPurchaseException exception =
                assertThrows
                        (InvalidPurchaseException.class, () -> {
                            ticketService.purchaseTickets((long) 1, ticketTypeRequests);
                        });

        assertTrue(exception.getMessage().contains("Child and Infant tickets cannot be purchased without purchasing an Adult ticket."));
    }

    @Test
    public void testValidSuccess() {
        TicketTypeRequest ticketTypeRequest1 = new TicketTypeRequest(TicketTypeRequest.Type.ADULT, 20);
        TicketTypeRequest ticketTypeRequest2 = new TicketTypeRequest(TicketTypeRequest.Type.INFANT, 1);
        TicketTypeRequest ticketTypeRequest3 = new TicketTypeRequest(TicketTypeRequest.Type.CHILD, 1);
        TicketTypeRequest[] ticketTypeRequests = {ticketTypeRequest1, ticketTypeRequest2, ticketTypeRequest3};
        ticketService.purchaseTickets(1L, ticketTypeRequests);
//        25*20 = 500 --> ADULT
//        15*1 = 15 --> CHILD
        verify(mockTicketPaymentService).makePayment(1L, 515);
        verify(mockSeatReservationService).reserveSeat(1L, 21);
    }

}
