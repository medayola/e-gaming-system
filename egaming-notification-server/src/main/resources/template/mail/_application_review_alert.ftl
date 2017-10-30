<#include "../layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Policy Quote Evaluation Notification</div>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear <strong>${headers.firstName}</strong>,</span>
            <br/>
            <br/>
            Your Policy quote for the purchase of <strong>${headers.schemeName}</strong> has been reviewed.
            <br />
            This is to inform you that your application has a/an
            <span style="font-weight: bold; color: red;">${headers.regStatus}</span> status.
            <br/>
            <br/>
            Your policy quote application reference is <strong>${headers.formRef}</strong>
            <br />
            <br />
            <span style="display: ${((headers.status?number) == 3)?string('display','none')}">
                <strong>Next Action</strong>:
                <br/>
                <br/>
                Please use the following link to pay for your approved <strong>${headers.schemeName}</strong> cover.
                <br/>
                <br/>
                <a class="btn btn-primary"
                   href="${headers.mainAppUrl}/pay/premium?app-ref=${headers.appRef}"
                   target="_top">
                    Pay Premium (${headers.amount})
                </a>
            </span>

            <br/>
            <br/>

            Sincerely,
            <br />
            <br />
            <p>
            Evaluating Officer<br />
                <strong>${headers.evaluationOffice}</strong>
            <p/>

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">