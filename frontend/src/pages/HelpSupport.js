import React, { useState } from 'react';
import { toast } from 'react-toastify';
import './HelpSupport.css';

/**
 * Help & Support Page
 * Provides FAQs, contact form, and support information
 */
const HelpSupport = () => {
  const [activeAccordion, setActiveAccordion] = useState(null);
  const [contactForm, setContactForm] = useState({
    name: '',
    email: '',
    subject: '',
    message: ''
  });
  const [submitting, setSubmitting] = useState(false);

  const faqs = [
    {
      id: 1,
      question: 'How do I place an order?',
      answer: 'Browse our collection of sweets, click on any item to view details, then click "Buy Now" to add it to your cart. Follow the checkout process to complete your purchase.'
    },
    {
      id: 2,
      question: 'What payment methods do you accept?',
      answer: 'We accept all major credit/debit cards, UPI payments, net banking, and popular digital wallets like Paytm, PhonePe, and Google Pay.'
    },
    {
      id: 3,
      question: 'How long does delivery take?',
      answer: 'Standard delivery takes 2-4 business days within major cities. For remote areas, delivery may take 5-7 business days. Express delivery is available for select locations.'
    },
    {
      id: 4,
      question: 'Can I return or exchange items?',
      answer: 'Due to the perishable nature of our products, we do not accept returns. However, if you receive damaged or incorrect items, please contact us within 24 hours for a replacement or refund.'
    },
    {
      id: 5,
      question: 'Are your sweets vegetarian?',
      answer: 'Most of our sweets are 100% vegetarian. Each product page clearly indicates if the item contains any non-vegetarian ingredients like gelatin.'
    },
    {
      id: 6,
      question: 'Do you offer bulk orders for events?',
      answer: 'Yes! We offer special pricing for bulk orders and can customize packaging for weddings, corporate events, and festivals. Contact us for custom quotes.'
    },
    {
      id: 7,
      question: 'How do I track my order?',
      answer: 'Once your order is shipped, you will receive an email/SMS with tracking details. You can also view your order status in the "My Orders" section of your account.'
    },
    {
      id: 8,
      question: 'What if I have dietary restrictions or allergies?',
      answer: 'All our products display ingredient information. If you have specific allergies, please check the product details or contact us before ordering. We also offer sugar-free options for select items.'
    }
  ];

  const toggleAccordion = (id) => {
    setActiveAccordion(activeAccordion === id ? null : id);
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setContactForm(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!contactForm.name || !contactForm.email || !contactForm.message) {
      toast.error('Please fill in all required fields');
      return;
    }

    setSubmitting(true);
    
    // Simulate form submission
    setTimeout(() => {
      toast.success('Your message has been sent! We\'ll get back to you soon.');
      setContactForm({ name: '', email: '', subject: '', message: '' });
      setSubmitting(false);
    }, 1500);
  };

  return (
    <div className="help-support-page">
      <div className="container">
        {/* Header */}
        <div className="help-header">
          <h1>💬 Help & Support</h1>
          <p>We're here to help! Find answers to common questions or reach out to our support team.</p>
        </div>

        {/* Quick Contact Cards */}
        <div className="quick-contact-grid">
          <div className="quick-contact-card">
            <span className="contact-icon">📞</span>
            <h3>Call Us</h3>
            <p>Mon-Sat, 9 AM - 8 PM</p>
            <a href="tel:+919876543210" className="contact-link">+91 98765 43210</a>
          </div>
          <div className="quick-contact-card">
            <span className="contact-icon">✉️</span>
            <h3>Email Us</h3>
            <p>Get response within 24 hours</p>
            <a href="mailto:support@apnimithai.com" className="contact-link">support@apnimithai.com</a>
          </div>
          <div className="quick-contact-card">
            <span className="contact-icon">💬</span>
            <h3>Live Chat</h3>
            <p>Available 24/7</p>
            <button className="contact-link btn-chat">Start Chat</button>
          </div>
          <div className="quick-contact-card">
            <span className="contact-icon">📍</span>
            <h3>Visit Us</h3>
            <p>ApniMithai HQ</p>
            <span className="contact-link">Mumbai, Maharashtra</span>
          </div>
        </div>

        {/* FAQ Section */}
        <div className="faq-section">
          <h2>❓ Frequently Asked Questions</h2>
          <div className="accordion">
            {faqs.map((faq) => (
              <div 
                key={faq.id} 
                className={`accordion-item ${activeAccordion === faq.id ? 'active' : ''}`}
              >
                <button 
                  className="accordion-header"
                  onClick={() => toggleAccordion(faq.id)}
                >
                  <span className="accordion-question">{faq.question}</span>
                  <span className="accordion-icon">
                    {activeAccordion === faq.id ? '−' : '+'}
                  </span>
                </button>
                <div className="accordion-body">
                  <p>{faq.answer}</p>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Contact Form Section */}
        <div className="contact-form-section">
          <h2>📝 Send Us a Message</h2>
          <p className="section-subtitle">Can't find what you're looking for? Drop us a message and we'll get back to you.</p>
          
          <form className="contact-form" onSubmit={handleSubmit}>
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="name">Your Name *</label>
                <input
                  type="text"
                  id="name"
                  name="name"
                  value={contactForm.name}
                  onChange={handleInputChange}
                  placeholder="Enter your name"
                  required
                />
              </div>
              <div className="form-group">
                <label htmlFor="email">Email Address *</label>
                <input
                  type="email"
                  id="email"
                  name="email"
                  value={contactForm.email}
                  onChange={handleInputChange}
                  placeholder="Enter your email"
                  required
                />
              </div>
            </div>
            <div className="form-group">
              <label htmlFor="subject">Subject</label>
              <input
                type="text"
                id="subject"
                name="subject"
                value={contactForm.subject}
                onChange={handleInputChange}
                placeholder="What's this about?"
              />
            </div>
            <div className="form-group">
              <label htmlFor="message">Message *</label>
              <textarea
                id="message"
                name="message"
                value={contactForm.message}
                onChange={handleInputChange}
                placeholder="Tell us how we can help..."
                rows="5"
                required
              ></textarea>
            </div>
            <button 
              type="submit" 
              className="btn btn-primary btn-submit"
              disabled={submitting}
            >
              {submitting ? 'Sending...' : 'Send Message'}
            </button>
          </form>
        </div>

        {/* Additional Info */}
        <div className="additional-info">
          <div className="info-card">
            <h3>🚚 Shipping Information</h3>
            <ul>
              <li>Free shipping on orders above ₹500</li>
              <li>Same-day delivery in select cities</li>
              <li>Temperature-controlled packaging</li>
              <li>Track your order in real-time</li>
            </ul>
          </div>
          <div className="info-card">
            <h3>🎁 Special Services</h3>
            <ul>
              <li>Custom gift packaging available</li>
              <li>Corporate bulk order discounts</li>
              <li>Festival special combos</li>
              <li>Subscription boxes available</li>
            </ul>
          </div>
          <div className="info-card">
            <h3>✅ Quality Promise</h3>
            <ul>
              <li>100% fresh ingredients</li>
              <li>No artificial preservatives</li>
              <li>FSSAI certified products</li>
              <li>Satisfaction guaranteed</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
};

export default HelpSupport;
