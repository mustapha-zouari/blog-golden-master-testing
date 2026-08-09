package com.example.invoicing;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/invoices")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class InvoiceResource {

    @Inject
    InvoiceFacade invoiceFacade;

    @POST
    public InvoiceDto createInvoice(final CreateInvoiceCommand command) {
        return invoiceFacade.createInvoice(command);
    }
}
