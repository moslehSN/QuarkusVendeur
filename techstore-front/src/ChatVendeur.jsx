import React, { useState, useRef, useEffect } from 'react';

export default function ChatVendeur() {
  const [messages, setMessages] = useState([
    { expediteur: 'ia', texte: 'Bonjour. Je suis votre conseiller TechStore. Que puis-je faire pour vous aujourd\'hui ?' }
  ]);
  const [saisie, setSaisie] = useState('');
  const [enChargement, setEnChargement] = useState(false);
  const finDesMessagesRef = useRef(null);

  const [afficherPopup, setAfficherPopup] = useState(false);
  const [formulaire, setFormulaire] = useState({ nom: '', email: '', produit: '' });
  const [statutCommande, setStatutCommande] = useState('');

  useEffect(() => {
    finDesMessagesRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const envoyerMessage = async (e) => {
    e.preventDefault();
    if (!saisie.trim()) return;

    const texteEnvoye = saisie;
    setMessages(prev => [...prev, { expediteur: 'client', texte: texteEnvoye }]);
    setSaisie('');
    setEnChargement(true);

    try {
      const reponse = await fetch(
        `http://127.0.0.1:8080/api/vendeur?clientId=billy&message=${encodeURIComponent(texteEnvoye)}`
      );
      
      const texteIA = await reponse.text();
      setMessages(prev => [...prev, { expediteur: 'ia', texte: texteIA }]);
    } catch (erreur) {
      console.error("Erreur de connexion:", erreur);
      setMessages(prev => [...prev, { expediteur: 'ia', texte: 'La connexion au service client a été interrompue.' }]);
    } finally {
      setEnChargement(false);
    }
  };

  const validerCommande = async (e) => {
    e.preventDefault(); 
    setStatutCommande('Traitement en cours...');

    try {
      const reponse = await fetch('http://127.0.0.1:8080/api/achat', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          nom: formulaire.nom,
          email: formulaire.email,
          produits: [formulaire.produit]
        })
      });

      if (reponse.ok) {
        const data = await reponse.json();
        setStatutCommande(`Commande ${data.numero} validée avec succès.`);
        
        setTimeout(() => {
          setAfficherPopup(false);
          setStatutCommande('');
          setFormulaire({ nom: '', email: '', produit: '' });
        }, 3000);

      } else {
        setStatutCommande('Erreur lors de la validation. Veuillez réessayer.');
      }
    } catch (erreur) {
      console.error(erreur);
      setStatutCommande('Erreur de communication avec le serveur.');
    }
  };

  return (
    <div style={{ maxWidth: '800px', margin: '40px auto', fontFamily: 'Arial, Helvetica, sans-serif', backgroundColor: '#ffffff', display: 'flex', flexDirection: 'column', height: '75vh', border: '1px solid #e6f0fa' }}>
      
      {/* En-tête minimaliste */}
      <div style={{ backgroundColor: '#ffffff', color: '#004085', padding: '20px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderBottom: '2px solid #e6f0fa' }}>
        <h2 style={{ margin: 0, fontSize: '1.2rem', fontWeight: 'normal' }}>Assistance TechStore</h2>
        <button 
          onClick={() => setAfficherPopup(true)}
          style={{ padding: '10px 20px', backgroundColor: '#0056b3', color: '#ffffff', border: 'none', cursor: 'pointer', fontSize: '0.9rem' }}
        >
          Passer Commande
        </button>
      </div>

      {/* Zone des messages épurée */}
      <div style={{ flex: 1, padding: '30px', overflowY: 'auto', backgroundColor: '#ffffff' }}>
        {messages.map((msg, index) => (
          <div key={index} style={{ display: 'flex', justifyContent: msg.expediteur === 'client' ? 'flex-end' : 'flex-start', marginBottom: '20px' }}>
            <div style={{
              maxWidth: '80%', 
              padding: '15px 20px',
              backgroundColor: msg.expediteur === 'client' ? '#f8f9fa' : '#f0f7ff',
              color: '#333333',
              border: msg.expediteur === 'client' ? '1px solid #e9ecef' : 'none',
              borderLeft: msg.expediteur === 'ia' ? '3px solid #0056b3' : 'none',
              lineHeight: '1.5'
            }}>
              {msg.texte}
            </div>
          </div>
        ))}
        {enChargement && (
          <div style={{ textAlign: 'left', color: '#6c757d', fontStyle: 'italic', margin: '10px 0', fontSize: '0.9rem' }}>
            Le conseiller rédige une réponse...
          </div>
        )}
        <div ref={finDesMessagesRef} />
      </div>

      {/* Zone de saisie rectiligne */}
      <form onSubmit={envoyerMessage} style={{ display: 'flex', padding: '20px', backgroundColor: '#ffffff', borderTop: '1px solid #e6f0fa' }}>
        <input 
          type="text" 
          value={saisie} 
          onChange={(e) => setSaisie(e.target.value)}
          placeholder="Écrivez votre message ici..."
          disabled={enChargement}
          style={{ flex: 1, padding: '15px', border: '1px solid #cce0f5', outline: 'none', backgroundColor: '#fcfdfe', color: '#333' }}
        />
        <button 
          type="submit" 
          disabled={enChargement}
          style={{ padding: '0 25px', backgroundColor: '#ffffff', color: '#0056b3', border: '1px solid #0056b3', marginLeft: '10px', cursor: 'pointer', fontSize: '0.9rem' }}
        >
          Envoyer
        </button>
      </form>

      {/* Pop-up de commande style modal pro */}
      {afficherPopup && (
        <div style={{ 
          position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, 
          backgroundColor: 'rgba(255,255,255,0.9)', display: 'flex', justifyContent: 'center', alignItems: 'center', zIndex: 1000 
        }}>
          <div style={{ backgroundColor: '#ffffff', padding: '40px', width: '100%', maxWidth: '400px', border: '1px solid #e6f0fa', boxShadow: '0 10px 30px rgba(0, 86, 179, 0.05)' }}>
            <h3 style={{ marginTop: 0, color: '#004085', fontWeight: 'normal', marginBottom: '25px' }}>Détails de la commande</h3>
            
            <form onSubmit={validerCommande} style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
              
              <div>
                <label style={{ display: 'block', marginBottom: '8px', fontSize: '0.85rem', color: '#666' }}>Nom complet</label>
                <input type="text" required value={formulaire.nom} onChange={e => setFormulaire({...formulaire, nom: e.target.value})} style={{ width: '100%', boxSizing: 'border-box', padding: '12px', border: '1px solid #cce0f5', backgroundColor: '#fcfdfe', outline: 'none' }} />
              </div>

              <div>
                <label style={{ display: 'block', marginBottom: '8px', fontSize: '0.85rem', color: '#666' }}>Adresse e-mail</label>
                <input type="email" required value={formulaire.email} onChange={e => setFormulaire({...formulaire, email: e.target.value})} style={{ width: '100%', boxSizing: 'border-box', padding: '12px', border: '1px solid #cce0f5', backgroundColor: '#fcfdfe', outline: 'none' }} />
              </div>

              <div>
                <label style={{ display: 'block', marginBottom: '8px', fontSize: '0.85rem', color: '#666' }}>Référence du produit</label>
                <input type="text" required placeholder="Ex: iPhone 17" value={formulaire.produit} onChange={e => setFormulaire({...formulaire, produit: e.target.value})} style={{ width: '100%', boxSizing: 'border-box', padding: '12px', border: '1px solid #cce0f5', backgroundColor: '#fcfdfe', outline: 'none' }} />
              </div>

              {statutCommande && (
                <div style={{ padding: '15px', backgroundColor: statutCommande.includes('succès') ? '#e6f0fa' : '#fff3f3', color: statutCommande.includes('succès') ? '#0056b3' : '#d9534f', fontSize: '0.85rem', borderLeft: statutCommande.includes('succès') ? '3px solid #0056b3' : '3px solid #d9534f' }}>
                  {statutCommande}
                </div>
              )}

              <div style={{ display: 'flex', gap: '10px', marginTop: '15px' }}>
                <button type="button" onClick={() => setAfficherPopup(false)} style={{ padding: '12px', backgroundColor: '#f8f9fa', color: '#333', border: '1px solid #e9ecef', cursor: 'pointer', flex: 1 }}>
                  Annuler
                </button>
                <button type="submit" style={{ padding: '12px', backgroundColor: '#0056b3', color: '#ffffff', border: 'none', cursor: 'pointer', flex: 1 }}>
                  Valider l'achat
                </button>
              </div>

            </form>
          </div>
        </div>
      )}

    </div>
  );
}