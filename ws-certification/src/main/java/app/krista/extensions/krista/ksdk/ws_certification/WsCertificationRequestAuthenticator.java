/*
 * Ws Certification Extension for Krista
 * Copyright (C) 2025 Krista Software
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>. 
 */

package app.krista.extensions.krista.ksdk.ws_certification;

import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Named;
import app.krista.extension.authorization.MustAuthenticateException;
import app.krista.extension.authorization.MustAuthorizeException;
import app.krista.extension.authorization.RequestAuthenticator;
import app.krista.extension.request.ProtoRequest;
import app.krista.extension.request.ProtoResponse;
import app.krista.extension.util.InvokerAttributeProvider;
import app.krista.ksdk.accounts.Account;
import app.krista.ksdk.accounts.AccountProvider;
import app.krista.ksdk.context.AuthorizationContext;
import app.krista.ksdk.context.RequestContext;
import app.krista.model.field.NamedField;
import org.jvnet.hk2.annotations.Service;

@Service
public final class WsCertificationRequestAuthenticator implements RequestAuthenticator {

    private final InvokerAttributeProvider<String> accountEmailProvider;
    private final AccountProvider accountProvider;

    @Inject
    public WsCertificationRequestAuthenticator(
            @Named("Account Email") InvokerAttributeProvider<String> accountEmailProvider,
            AccountProvider accountProvider) {

        this.accountEmailProvider = accountEmailProvider;
        this.accountProvider = accountProvider;
    }

    @Override
    public String getScheme() {
        return "test";
    }

    @Override
    public Set<String> getSupportedProtocols() {
        return Set.of();
    }

    @Override
    public String getAuthenticatedAccountId(ProtoRequest protoRequest) {
        return lookupAccountId();
    }

    private String lookupAccountId() {
        Account account = accountProvider.lookupAccount(accountEmailProvider.get());
        return account == null ? null : account.getAccountId();
    }

    @Override
    public boolean setServiceAuthorization(String s) {
        return false;
    }

    @Override
    public Map<String, NamedField> getAttributeFields() {
        return Map.of();
    }

    @Override
    public ProtoResponse getMustAuthenticateResponse(MustAuthenticateException e, ProtoRequest protoRequest) {
        return null;
    }

    @Override
    public AuthorizationResponse getMustAuthenticateResponse(MustAuthenticateException e) {
        return null;
    }

    @Override
    public ProtoResponse getMustAuthorizeResponse(MustAuthorizeException e, ProtoRequest protoRequest) {
        return null;
    }

    @Override
    public AuthorizationResponse getMustAuthorizeResponse(MustAuthorizeException e) {
        return null;
    }

}
