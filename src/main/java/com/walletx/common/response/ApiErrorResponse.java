
package com.walletx.common.response;

import java.time.OffsetDateTime;

public record ApiErrorResponse(
        int status,
        String message,
        OffsetDateTime timestamp
) {
}
