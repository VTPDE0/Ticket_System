package iu.piisj.eventmanager.accessmanagement;

import iu.piisj.eventmanager.usermanagement.User;
import iu.piisj.eventmanager.usermanagement.UserRole;
import jakarta.faces.context.FacesContext;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

@OrganizerOnly
@Interceptor
public class OrganizerOnlyInterceptor {

    @AroundInvoke
    public Object checkAccess(InvocationContext ctx) throws Exception {

        FacesContext faces = FacesContext.getCurrentInstance();

        if (faces == null){
            throw new SecurityException("Kein FacesContext Objekt gefunden.");
        }

        User user = (User) faces.getExternalContext().getSessionMap().get("user");

        if (user == null){
            throw new SecurityException("Es ist kein Benutzer eingeloggt.");
        }

        // Check: user must be ADMIN, TESTMANAGER, or REQUIREMENTS_ENGINEER (not TESTER)
        if (user.getRole() == UserRole.TESTER){
            throw new SecurityException("Unzureichende Autorisierung.");
        }

        return ctx.proceed();
    }
}
