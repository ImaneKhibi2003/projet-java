package com.antigaspi.web;

import com.antigaspi.model.Role;
import com.antigaspi.model.Utilisateur;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Requête et réponse simulées pour tester un servlet qui prépare une page (JSP).
 * Les attributs posés par le servlet (req.setAttribute) sont conservés dans la table "attributs".
 */
public class RequeteSimulee {

    public final HttpServletRequest req = mock(HttpServletRequest.class);
    public final HttpServletResponse resp = mock(HttpServletResponse.class);
    public final HttpSession session = mock(HttpSession.class);
    public final RequestDispatcher dispatcher = mock(RequestDispatcher.class);
    public final Map<String, Object> attributs = new HashMap<>();

    public RequeteSimulee() {
        when(req.getContextPath()).thenReturn("/antigaspi");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        doAnswer(appel -> {
            attributs.put(appel.getArgument(0), appel.getArgument(1));
            return null;
        }).when(req).setAttribute(anyString(), any());
    }

    public RequeteSimulee parametre(String nom, String valeur) {
        when(req.getParameter(nom)).thenReturn(valeur);
        return this;
    }

    /** Simule un utilisateur connecté (attribut de session "utilisateur"). */
    public RequeteSimulee connecte(long id, Role role) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(id);
        utilisateur.setRole(role);
        when(session.getAttribute("utilisateur")).thenReturn(utilisateur);
        when(req.getSession(false)).thenReturn(session);
        when(req.getSession()).thenReturn(session);
        return this;
    }

    public <T> T attribut(String nom, Class<T> type) {
        return type.cast(attributs.get(nom));
    }
}
